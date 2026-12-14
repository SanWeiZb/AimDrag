package com.example.aimdrag;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;

import java.util.Locale;

public class AimAssistCommand extends CommandBase {
    private final AimAssistHandler handler;

    public AimAssistCommand(AimAssistHandler handler) {
        this.handler = handler;
    }

    @Override
    public String getCommandName() {
        return "aimassist";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/aimassist <on|off|toggle|range <方块数>|sensitivity <倍率>|status>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) throws CommandException {
        if (args.length == 0) {
            showHelp(sender);
            return;
        }

        String subCommand = args[0].toLowerCase(Locale.ROOT);
        if ("on".equals(subCommand)) {
            handler.setEnabled(true);
            reply(sender, "AimDrag 已开启。");
            return;
        }
        if ("off".equals(subCommand)) {
            handler.setEnabled(false);
            reply(sender, "AimDrag 已关闭，灵敏度已恢复。");
            return;
        }
        if ("toggle".equals(subCommand)) {
            handler.toggle();
            reply(sender, "AimDrag " + (handler.isEnabled() ? "已开启。" : "已关闭，灵敏度已恢复。"));
            return;
        }
        if ("status".equals(subCommand)) {
            reply(sender, String.format(Locale.ROOT,
                    "AimDrag: %s | range=%.2f | sensitivity=%.2f",
                    handler.isEnabled() ? "ON" : "OFF",
                    handler.getRange(), handler.getSensitivityMultiplier()));
            return;
        }

        if ("range".equals(subCommand)) {
            if (args.length != 2) {
                reply(sender, "用法：/aimassist range <1-32>");
                return;
            }
            try {
                double value = Double.parseDouble(args[1]);
                if (!handler.setRange(value)) {
                    reply(sender, "距离必须在 1 到 32 格之间。");
                    return;
                }
                reply(sender, String.format(Locale.ROOT, "检测距离已设为 %.2f 格。", handler.getRange()));
            } catch (NumberFormatException ex) {
                reply(sender, "距离必须是数字，例如：/aimassist range 4.5");
            }
            return;
        }

        if ("sensitivity".equals(subCommand)) {
            if (args.length != 2) {
                reply(sender, "用法：/aimassist sensitivity <0.05-1.0>");
                return;
            }
            try {
                double value = Double.parseDouble(args[1]);
                if (!handler.setSensitivityMultiplier(value)) {
                    reply(sender, "倍率必须在 0.05 到 1.0 之间；0.35 表示设置值的 35%。");
                    return;
                }
                reply(sender, String.format(Locale.ROOT, "灵敏度倍率已设为 %.2f。", handler.getSensitivityMultiplier()));
            } catch (NumberFormatException ex) {
                reply(sender, "倍率必须是数字，例如：/aimassist sensitivity 0.35");
            }
            return;
        }

        showHelp(sender);
    }

    private void showHelp(ICommandSender sender) {
        reply(sender, "指令：/aimassist on | off | toggle | range <1-32> | sensitivity <0.05-1.0> | status");
    }

    private void reply(ICommandSender sender, String message) {
        sender.addChatMessage(new ChatComponentText("[AimDrag] " + message));
    }
}
