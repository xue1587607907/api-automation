package com.xue.entity;
import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

@Data
public class CaseInfo {

    @Excel(name = "序号(caseId)")
    private String caseId;

    @Excel(name = "接口模块(interface)")
    private String interfaceModule;

    @Excel(name = "用例标题(title)")
    private String caseTitle;

    @Excel(name = "请求头(requestHeader)")
    private String requestHead;

    @Excel(name = "请求方式(method)")
    private String requestMethod;

    @Excel(name = "接口地址(url)")
    private String interfaceUrl;

    @Excel(name = "参数输入(inputParams)")
    private String requestParams;

    @Excel(name = "期望返回结果(expected)")
    private String expectedResult;

    @Excel(name = "提取表达式(extractExper)")
    private String extractExpression;

    @Excel(name = "数据库断言(DBExpect)")
    private String dbExpect;


}
