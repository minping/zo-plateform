package com.zo.platform.starter.office.word.service;

import java.util.Map;

/**
 * @author zhoump
 * @date 2026/12/8
 * @purpose
 */
public interface WordMergeService {

    /**
     * LINQ 报表引擎版
     * @param templateBytes
     * @param data
     * @return
     * @throws Exception
     */
    byte[] mergeWordTemplate(byte[] templateBytes, Map<String, Object> data) throws Exception;
    byte[] mergeWordTemplateToPdf(byte[] templateBytes, Map<String, Object> data) throws Exception;

    /**
     * 传统邮件合并
     * @param templateBytes
     * @param data
     * @return
     * @throws Exception
     */
    byte[] mergeWordByMailMerge(byte[] templateBytes, Map<String, Object> data) throws Exception;
    byte[] mergeWordByMailMergeToPdf(byte[] templateBytes, Map<String, Object> data) throws Exception;

}
