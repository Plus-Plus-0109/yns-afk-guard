package com.yanostar.ynsafkguard.integration;

import com.yanostar.ynsafkguard.config.GuardConfigScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public final class YnsAfkGuardModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return GuardConfigScreen::create;
    }
}
