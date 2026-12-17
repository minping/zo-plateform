package com.zo.platform.starter.office.configuration;

import com.zo.platform.starter.console.version.Version;
import com.zo.platform.starter.office.constant.OfficeConstant;
import com.zo.platform.starter.office.excel.util.JxlsCommandRegister;
import com.zo.platform.starter.office.word.service.WordMergeService;
import com.zo.platform.starter.office.word.service.impl.WordMergeServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author zhoump
 * @date 2026/11/26
 * @purpose
 */
@Configuration
public class OfficeAutoConfiguration {

    @Bean
    public Version officeVersion(){
        return new Version(OfficeConstant.VERSION_NAME,OfficeConstant.VERSION_CODE);
    }

    @Bean
    public JxlsCommandRegister jxlsCommandRegister(){
        return new JxlsCommandRegister();
    }

    @Bean
    public WordMergeService wordMergeService(){
        return new WordMergeServiceImpl();
    }
}
