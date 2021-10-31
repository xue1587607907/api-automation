package com.xue.testcase;

import com.xue.common.BaseTest;
import com.xue.constants.Constant;
import com.xue.data.Environment;
import com.xue.entity.CaseInfo;
import com.xue.utils.ExcelUtils;
import com.xue.utils.RandomUtils;
import io.restassured.response.Response;
import org.testng.annotations.*;

public class InvestFlowTest extends BaseTest {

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
    public Object[]  providerData(){
        return ExcelUtils.readAllData(Constant.DATA_PATH, 4).toArray();
    }

    @Test(dataProvider = "providerData")
    public void investFlowTest(CaseInfo caseInfo){
        caseInfo = paramsReplace(caseInfo);
        Response response = sendRequest(caseInfo);
        assertEqualsResponse(caseInfo, response);
        extractToEnvironment(response, caseInfo);
        assertDB(caseInfo);
    }



}
