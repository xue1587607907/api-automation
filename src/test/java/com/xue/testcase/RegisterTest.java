package com.xue.testcase;

import com.xue.common.BaseTest;
import com.xue.constants.Constant;
import com.xue.data.Environment;
import com.xue.entity.CaseInfo;
import com.xue.utils.*;
import io.restassured.response.Response;
import org.testng.annotations.*;


/**
 * @author xue
 * @ClassName: RegisterTest
 * @Date: Created in 12:56 2021/10/30
 * @Description:
 */
public class RegisterTest extends BaseTest {

    @BeforeClass
    public void beforeClass(){
        String mobilePhone1 = RandomUtils.getUnRegisterPhone();
        String mobilePhone2 = RandomUtils.getUnRegisterPhone();
        String mobilePhone3 = RandomUtils.getUnRegisterPhone();
        Environment.envMap.put("mobile_phone1", mobilePhone1);
        Environment.envMap.put("mobile_phone2", mobilePhone2);
        Environment.envMap.put("mobile_phone3", mobilePhone3);
    }

    @DataProvider
    public Object[] providerRegisterData(){
        return ExcelUtils.readAllData(Constant.DATA_PATH, 1).toArray();
    }

    @Test(dataProvider = "providerRegisterData")
    public void registerRequest(CaseInfo caseInfo){
        caseInfo = paramsReplace(caseInfo);
        Response response = sendRequest(caseInfo);
        assertEqualsResponse(caseInfo, response);
        assertDB(caseInfo);
    }




}
