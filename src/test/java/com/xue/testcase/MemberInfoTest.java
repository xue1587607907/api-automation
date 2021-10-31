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
 * @ClassName: MemberInfoTest
 * @Date: Created in 14:26 2021/10/31
 * @Description:
 */
public class MemberInfoTest extends BaseTest {

    @DataProvider
    public Object[] providerMemberInfo(){
        return ExcelUtils.readAllData(Constant.DATA_PATH, 3).toArray();
    }

    @BeforeClass
    public void beforeClass(){
        String phone = RandomUtils.getUnRegisterPhone();
        Environment.envMap.put("mobile_phone",  phone);
    }

    @Test(dataProvider = "providerMemberInfo")
    public void getMemberInfo(CaseInfo caseInfo){
        caseInfo = paramsReplace(caseInfo);
        Response response = sendRequest(caseInfo);
        assertEqualsResponse(caseInfo, response);
        extractToEnvironment(response, caseInfo);
        assertDB(caseInfo);
    }
}
