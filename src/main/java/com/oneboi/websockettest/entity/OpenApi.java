package com.oneboi.websockettest.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 开放平台 API 配置实体，对应表 bos_open_apis。
 * <p>
 * 用于定义对外开放接口的基础信息、鉴权/验签规则、加密配置以及处理执行方式。
 * 一个接口记录通过 apiNo 唯一标识，通过 apiPath 唯一定位请求路径。
 */
@Data
@TableName("bos_open_apis")
public class OpenApi {

    /**
     * 主键 ID（自增）。
     */
    @TableId(value = "fid", type = IdType.AUTO)
    private Long fid;

    /**
     * 接口编码，业务唯一标识，对应字段 api_no。
     */
    private String apiNo;

    /**
     * 接口名称，用于展示和识别接口用途。
     */
    private String apiName;

    /**
     * 接口请求 Path（唯一），例如 /open/api/user/query。
     */
    private String apiPath;

    /**
     * 请求方式，如 GET、POST、PUT、DELETE、PATCH。
     */
    private String apiMethod;

    /**
     * 接口描述/应用描述，说明接口业务含义。
     */
    private String apiDesc;

    /**
     * 结果表达式，用于从接口返回结果中提取指定数据，例如 data.result。
     */
    private String apiResultExp;

    /**
     * 是否开启身份验证：true 表示需要鉴权，false 表示匿名访问。
     */
    private Boolean apiAuth;

    /**
     * 签名方式，例如 MD5、RSA 等。
     */
    private String apiSign;

    /**
     * 已签名字段，即请求中携带签名的参数名，例如 sign。
     */
    private String apiSignedField;

    /**
     * 需验签字段，多个字段以逗号分隔，参与签名计算的业务字段。
     */
    private String apiVerifyFields;

    /**
     * APPID 字段名，默认 appId。
     */
    private String apiAppIdField;

    /**
     * 验签时间戳字段名，默认 timestamp。
     */
    private String apiTimestampField;

    /**
     * 签名解析业务字段名，默认 biz_content。
     */
    private String apiBizContent;

    /**
     * 创建者用户 ID。
     */
    private Long creator;

    /**
     * 创建时间。
     */
    private LocalDateTime createTime;

    /**
     * 最后修改者用户 ID。
     */
    private Long lastEditor;

    /**
     * 最后修改时间。
     */
    private LocalDateTime lastEditTime;

    /**
     * 执行类型：0 业务流程、1 代码、2 指定系统方法。
     */
    private Integer handlerType;

    /**
     * 执行标识：对应流程编码、代码处理器标识或系统方法标识。
     */
    private String handlerMark;

    /**
     * 是否启用：true 启用，false 停用。
     */
    private Boolean enable;

    /**
     * 签名数据组装方式：0 Map，1 String。
     */
    private Integer apiDataMake;

    /**
     * 加密方式，例如 AES、RSA 等。
     */
    private String apiEncipher;

    /**
     * 接口侧加密字段配置。
     */
    private String apiEncipherField;

    /**
     * 应用侧加密字段配置。
     */
    private String appEncipherField;

    /**
     * 应用侧加密数据配置。
     */
    private String appEncipherDatal;

    /**
     * 应用侧加密 Header 配置。
     */
    private String appEncipherHeader;
}
