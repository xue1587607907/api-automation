package com.xue.common;
import com.xue.constants.Constant;
import com.xue.data.Environment;
import com.xue.entity.CaseInfo;
import com.xue.utils.JdbcUtils;
import com.xue.utils.JsonUtils;
import io.qameta.allure.Allure;
import io.restassured.RestAssured;
import io.restassured.config.LogConfig;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeSuite;
import java.io.*;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import static io.restassured.config.JsonConfig.jsonConfig;
import static io.restassured.path.json.config.JsonPathConfig.NumberReturnType.BIG_DECIMAL;


public class BaseTest {

    @BeforeSuite
    public void before() {
        // 把json小数的返回类型配置成BigDecimal类型
        RestAssured.config = RestAssured.config().jsonConfig(jsonConfig().numberReturnType(BIG_DECIMAL));
        RestAssured.baseURI = Constant.BASE_URL;
    }

    /**
     * 通过RestAssured发送http请求
     *
     * @param caseInfo Excel中的case
     * @return  返回响应结果
     */
    public Response sendRequest(CaseInfo caseInfo) {

        //给每个请求添加日志
        String logFilePath = "";
        if (!Constant.SHOW_CONSOLE_LOG){
            File file = new File("logs\\" +caseInfo.getInterfaceModule());
            if (!file.exists()){
                file.mkdirs();
            }
            logFilePath = "logs\\" + caseInfo.getInterfaceModule()+"\\"+caseInfo.getInterfaceModule()+"_"+caseInfo.getCaseId()+".log";
            PrintStream printStream = null;
            try {
                printStream = new PrintStream(logFilePath);
            }catch (FileNotFoundException e){
                e.printStackTrace();
            }
            RestAssured.config = RestAssured.config().logConfig(LogConfig.logConfig().defaultStream(printStream));
        }

        Response response;
        String requestParams = caseInfo.getRequestParams();
        Map<String, Object> map = JsonUtils.jsonToMap(caseInfo.getRequestHead());
        String url = caseInfo.getInterfaceUrl();
        String method = caseInfo.getRequestMethod();

        if ("get".equalsIgnoreCase(method)) {
            if (requestParams != null) {
                response = RestAssured.given().log().all().headers(map).queryParam(requestParams).when().get(url).then().log().all().extract().response();
            } else {
                response = RestAssured.given().log().all().headers(map).when().get(url).then().log().all().extract().response();
            }
        } else if ("post".equalsIgnoreCase(method)) {
            response = RestAssured.given().log().all().headers(map).body(requestParams).when().post(url).then().log().all().extract().response();
        } else if ("patch".equalsIgnoreCase(method)) {
            response = RestAssured.given().log().all().headers(map).body(requestParams).when().patch(url).then().log().all().extract().response();
        } else if ("delete".equalsIgnoreCase(method)) {
            response = RestAssured.given().log().all().headers(map).body(requestParams).when().delete(url).then().log().all().extract().response();
        }else{
            response = RestAssured.given().log().all().headers(map).body(requestParams).when().put(url).then().log().all().extract().response();
        }

        //这里执行添加XX信息到日志文件中（logFilepath）,请求结束之后将接口日志添加到allure报表中
        if (!Constant.SHOW_CONSOLE_LOG){
            try {
                Allure.addAttachment("接口请求响应日志", new FileInputStream(logFilePath));
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }
        }

        return response;
    }


    /**
     * 响应结果断言封装
     *
     * @param caseInfo
     * @param res
     */
    public void assertEqualsResponse(CaseInfo caseInfo, Response res) {
        if (caseInfo.getExpectedResult() != null) {
            Map<String, Object> map = JsonUtils.jsonToMap(caseInfo.getExpectedResult());
            for (String key : map.keySet()) {
                Object actualValue = res.jsonPath().get(key);
                System.out.println("实际值:" + actualValue);
                Object expectValue = map.get(key);
                System.out.println("期望值:" + expectValue);
                Assert.assertEquals(actualValue, expectValue);
            }
        }
    }

    /**
     * 数据库断言封装
     *
     * @param caseInfo
     */
    public void assertDB(CaseInfo caseInfo){
        String dbExpectValue = caseInfo.getDbExpect();
        if (dbExpectValue!=null) {
            Map<String, Object> map = JsonUtils.jsonToMap(dbExpectValue);
            for (String key : map.keySet()) {
                Object dbActualValue = JdbcUtils.queryValue(key);
                if (dbActualValue instanceof Long) {
                    Integer expectValue = (Integer) map.get(key);
                    System.out.println("数据库实际值:"+ dbActualValue);
                    long expValue = expectValue.longValue();
                    System.out.println("Excel期望值:"+ expValue);
                    Assert.assertEquals(expValue, dbActualValue);
                } else {
                    Object expectValue = map.get(key);
                    Assert.assertEquals(expectValue, dbActualValue);
                }
            }
        }

    }

    /**
     * 将Excel中需要提取的值保存到全局map中
     *
     * @param response
     * @param caseInfo
     */
    public void extractToEnvironment(Response response, CaseInfo caseInfo) {
        String extractExpression = caseInfo.getExtractExpression();
        if (extractExpression != null) {
            Map<String, Object> map = JsonUtils.jsonToMap(extractExpression);
            for (String key : map.keySet()) {
                Object value = map.get(key);
                Object actualValue = response.jsonPath().get(value.toString());
                Environment.envMap.put(key, actualValue);
            }
        }
    }

    /**
     * 正则匹配excel中的{{}}的值并通过全局map的值进行替换
     *
     * @param orgStr
     * @return
     */
    public String regexReplace(String orgStr) {
        if (orgStr != null) {
            Pattern pattern = Pattern.compile("\\{\\{(.*?)\\}\\}");
            Matcher matcher = pattern.matcher(orgStr);
            while (matcher.find()) {
                String allFindStr = matcher.group(0);
                String innerStr = matcher.group(1);
                Object replaceStr = Environment.envMap.get(innerStr);
                orgStr = orgStr.replace(allFindStr, replaceStr.toString());
            }
        }
        return orgStr;
    }

    /**
     * 替换case中所有含有{{}}的字段为指定值
     *
     * @param caseInfo
     * @return
     */
    public CaseInfo paramsReplace(CaseInfo caseInfo) {
        //参数替换
        String requestHead = caseInfo.getRequestHead();
        caseInfo.setRequestHead(regexReplace(requestHead));
        String url = caseInfo.getInterfaceUrl();
        caseInfo.setInterfaceUrl(regexReplace(url));
        String requestParams = caseInfo.getRequestParams();
        caseInfo.setRequestParams(regexReplace(requestParams));
        String expectedResult = caseInfo.getExpectedResult();
        caseInfo.setExpectedResult(regexReplace(expectedResult));
        String dbAssert = caseInfo.getDbExpect();
        caseInfo.setDbExpect(regexReplace(dbAssert));
        return caseInfo;
    }
}
