package com.xue.testcase;
import com.xue.common.BaseTest;
import com.xue.constants.Constant;
import com.xue.data.Environment;
import com.xue.entity.CaseInfo;
import com.xue.utils.ExcelUtils;
import com.xue.utils.RandomUtils;
import io.restassured.response.Response;
import org.testng.annotations.*;


/**
 * @author xue
 * @ClassName: LoginTest
 * @Date: Created in 14:25 2021/10/30
 * @Description:
 */
public class LoginTest extends BaseTest {

    @BeforeTest
    public void beforeTest(){
        CaseInfo caseInfo = ExcelUtils.readOneData(Constant.DATA_PATH, 2, 1);
        Environment.envMap.put("mobile_phone", RandomUtils.getUnRegisterPhone());
        caseInfo = paramsReplace(caseInfo);
        Response response = sendRequest(caseInfo);
        extractToEnvironment(response, caseInfo);
        System.out.println("map的内容:"+Environment.envMap);

    }

    @DataProvider
    public Object[] providerLoginData(){
        return ExcelUtils.readSpecialData(Constant.DATA_PATH, 2,2).toArray();
    }

    @Test(dataProvider = "providerLoginData")
    public void loginRequest(CaseInfo caseInfo){
        paramsReplace(caseInfo);
        Response response = sendRequest(caseInfo);
        assertEqualsResponse(caseInfo, response);
    }




}
