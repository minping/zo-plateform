package com.zo.platform.starter.office.excel.util;

import com.zo.platform.starter.office.excel.command.AutoMergeCommand;
import com.zo.platform.starter.office.excel.command.FontCommand;
import com.zo.platform.starter.office.excel.command.MergeCommand;
import org.jxls.builder.xls.AreaCommand;
import org.jxls.builder.xls.XlsCommentAreaBuilder;
import org.jxls.command.*;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

/**
 * @author zhoump
 * @date 2026/12/3
 * @purpose JXLS 注册自定义指令
 */
public class JxlsCommandRegister {

    @PostConstruct
    public void register() {
        XlsCommentAreaBuilder.addCommandMapping(AutoMergeCommand.COMMAND_NAME, AutoMergeCommand.class);
        XlsCommentAreaBuilder.addCommandMapping(FontCommand.COMMAND_NAME, FontCommand.class);
        XlsCommentAreaBuilder.addCommandMapping(MergeCommand.COMMAND_NAME, MergeCommand.class);
        XlsCommentAreaBuilder.addCommandMapping(ImageCommand.COMMAND_NAME, ImageCommand.class);
        XlsCommentAreaBuilder.addCommandMapping(EachCommand.COMMAND_NAME, EachCommand.class);
        XlsCommentAreaBuilder.addCommandMapping(IfCommand.COMMAND_NAME, IfCommand.class);
        XlsCommentAreaBuilder.addCommandMapping(AreaCommand.COMMAND_NAME, AreaCommand.class);
        XlsCommentAreaBuilder.addCommandMapping(GridCommand.COMMAND_NAME, GridCommand.class);
        XlsCommentAreaBuilder.addCommandMapping(UpdateCellCommand.COMMAND_NAME, UpdateCellCommand.class);
    }
}
