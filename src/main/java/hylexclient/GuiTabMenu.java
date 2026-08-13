package hylexclient;

import net.minecraft.client.gui.GuiScreen;
import hylexclient.modules.ClientModule;
import hylexclient.modules.ModuleManager;
import net.lax1dude.eaglercraft.v1_8.internal.KeyboardConstants;
import net.lax1dude.eaglercraft.v1_8.Mouse;
import java.util.ArrayList;
import java.util.List;

public class GuiTabMenu extends GuiScreen {
    private final String[] categories = {"Render", "Utility", "Misc", "Plugins", "Exp"};
    private int selectedCategoryIndex = 0;
    private String searchQuery = "";
    private boolean isSearching = false;

    private int scrollOffset = 0;
    private static final int ROW_HEIGHT = 68; 

    @Override
    public void initGui() {
        super.initGui();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();

        int panelWidth = 500;
        int panelHeight = 280;
        int panelX = (this.width - panelWidth) / 2;
        int panelY = (this.height - panelHeight) / 2;

        drawRect(panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xFF121212);

        int sidebarWidth = 130;
        drawRect(panelX, panelY, panelX + sidebarWidth, panelY + panelHeight, 0xFF181818);

        drawString(this.fontRendererObj, "Hylex Client", panelX + 15, panelY + 20, 0xFFFFFFFF);

        int closeX = panelX + panelWidth - 25;
        int closeY = panelY + 15;
        drawString(this.fontRendererObj, "X", closeX, closeY, 0xFFAAAAAA);

        int catStartY = panelY + 95;
        int catHeight = 30;
        for (int i = 0; i < categories.length; i++) {
            boolean isSelected = (i == selectedCategoryIndex) && searchQuery.isEmpty();
            int catY = catStartY + (i * 36);

            if (isSelected) {
                drawRect(panelX + 12, catY, panelX + sidebarWidth - 12, catY + catHeight, 0xFF2A2A2A);
            }

            int textColor = isSelected ? 0xFFFFFFFF : 0xFFAAAAAA;
            drawString(this.fontRendererObj, categories[i], panelX + 22, catY + 10, textColor);
        }

        int searchBoxX = panelX + 12;
        int searchBoxY = panelY + 55;
        int searchBoxW = sidebarWidth - 24;
        int searchBoxH = 24;
        drawRect(searchBoxX, searchBoxY, searchBoxX + searchBoxW, searchBoxY + searchBoxH, 0xFF222222);
        
        String displaySearchText = searchQuery.isEmpty() && !isSearching ? "Search..." : searchQuery + (isSearching ? "_" : "");
        int searchTextColor = searchQuery.isEmpty() && !isSearching ? 0xFF666666 : 0xFFFFFFFF;
        drawString(this.fontRendererObj, displaySearchText, searchBoxX + 6, searchBoxY + 8, searchTextColor);

        int contentX = panelX + sidebarWidth + 20;
        int contentY = panelY + 25;
        String headerTitle = searchQuery.isEmpty() ? categories[selectedCategoryIndex] : "Search Results";
        drawString(this.fontRendererObj, headerTitle, contentX, contentY, 0xFFFFFFFF);

        List<ClientModule> mods = new ArrayList<>();
        if (!searchQuery.isEmpty()) {
            for (ClientModule m : ModuleManager.getAllModules()) {
                if (m.getName().toLowerCase().contains(searchQuery.toLowerCase())) {
                    mods.add(m);
                }
            }
        } else {
            mods = ModuleManager.getModulesByCategory(categories[selectedCategoryIndex]);
        }

        int modStartY = contentY + 35;
        int colWidth = 165;
        int colGap = 10;
        int modBoxHeight = 52;

        int visibleTop = modStartY;
        int visibleBottom = panelY + panelHeight - 10;
        clampScroll(mods.size(), visibleBottom - visibleTop);

        for (int j = 0; j < mods.size(); j++) {
            ClientModule m = mods.get(j);
            int col = j % 2;
            int row = j / 2;

            int modBoxX = contentX + (col * (colWidth + colGap));
            int modBoxY = modStartY + (row * ROW_HEIGHT) - scrollOffset;

            if (modBoxY + modBoxHeight < visibleTop || modBoxY > visibleBottom) {
                continue;
            }

            drawRect(modBoxX, modBoxY, modBoxX + colWidth, modBoxY + modBoxHeight, 0xFF1A1A1A);

            drawString(this.fontRendererObj, m.getName(), modBoxX + 10, modBoxY + 6, 0xFFFFFFFF);

            if (m.hasSubOption()) {
                drawRect(modBoxX + 8, modBoxY + 26, modBoxX + colWidth - 8, modBoxY + 46, 0xFF252525);
                drawString(this.fontRendererObj, m.getSubOptionString(), modBoxX + 12, modBoxY + 32, 0xFFAAAAAA);
            }

            int switchWidth = 30;
            int switchHeight = 16;
            int switchX = modBoxX + colWidth - switchWidth - 8;
            int switchY = modBoxY + 6;

            boolean toggled = m.isToggled();
            int trackColor = toggled ? 0xFF888888 : 0xFF333333;
            drawRect(switchX, switchY, switchX + switchWidth, switchY + switchHeight, trackColor);

            int knobX = toggled ? (switchX + switchWidth - 12) : (switchX + 2);
            int knobY = switchY + 2;
            drawRect(knobX, knobY, knobX + 10, knobY + 12, 0xFFFFFFFF);
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton == 0) {
            int panelWidth = 500;
            int panelHeight = 280;
            int panelX = (this.width - panelWidth) / 2;
            int panelY = (this.height - panelHeight) / 2;
            int sidebarWidth = 130;

            int closeX = panelX + panelWidth - 25;
            int closeY = panelY + 15;
            if (mouseX >= closeX - 4 && mouseX <= closeX + 14 && mouseY >= closeY - 4 && mouseY <= closeY + 14) {
                this.mc.displayGuiScreen(null);
                return;
            }

            int searchBoxX = panelX + 12;
            int searchBoxY = panelY + 55;
            int searchBoxW = sidebarWidth - 24;
            int searchBoxH = 24;
            if (mouseX >= searchBoxX && mouseX <= searchBoxX + searchBoxW && mouseY >= searchBoxY && mouseY <= searchBoxY + searchBoxH) {
                isSearching = true;
                return;
            } else {
                isSearching = false;
            }

            int catStartY = panelY + 95;
            int catHeight = 30;

            for (int i = 0; i < categories.length; i++) {
                int catY = catStartY + (i * 36);
                if (mouseX >= panelX + 12 && mouseX <= panelX + sidebarWidth - 12 && mouseY >= catY && mouseY <= catY + catHeight) {
                    selectedCategoryIndex = i;
                    searchQuery = "";
                    isSearching = false;
                    scrollOffset = 0;
                    return;
                }
            }

            int contentX = panelX + sidebarWidth + 20;
            int contentY = panelY + 25;
            int modStartY = contentY + 35;
            int colWidth = 165;
            int colGap = 10;

            List<ClientModule> mods = new ArrayList<>();
            if (!searchQuery.isEmpty()) {
                for (ClientModule m : ModuleManager.getAllModules()) {
                    if (m.getName().toLowerCase().contains(searchQuery.toLowerCase())) {
                        mods.add(m);
                    }
                }
            } else {
                mods = ModuleManager.getModulesByCategory(categories[selectedCategoryIndex]);
            }

            for (int j = 0; j < mods.size(); j++) {
                int col = j % 2;
                int row = j / 2;
                int modBoxX = contentX + (col * (colWidth + colGap));
                int modBoxY = modStartY + (row * ROW_HEIGHT) - scrollOffset;

                int switchWidth = 30;
                int switchHeight = 16;
                int switchX = modBoxX + colWidth - switchWidth - 8;
                int switchY = modBoxY + 6;

                if (mouseX >= switchX && mouseX <= switchX + switchWidth && mouseY >= switchY && mouseY <= switchY + switchHeight) {
                    mods.get(j).toggle();
                    return;
                }

                ClientModule m = mods.get(j);
                if (m.hasSubOption()) {
                    if (mouseX >= modBoxX + 8 && mouseX <= modBoxX + colWidth - 8 && mouseY >= modBoxY + 26 && mouseY <= modBoxY + 46) {
                        m.cycleSubOption();
                        return;
                    }
                }
            }
        }
    }

    @Override
    public void handleMouseInput() throws java.io.IOException {
        super.handleMouseInput();

        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            int scrollAmount = 20;
            if (wheel > 0) {
                scrollOffset -= scrollAmount;
            } else {
                scrollOffset += scrollAmount;
            }

            List<ClientModule> mods;
            if (!searchQuery.isEmpty()) {
                mods = new ArrayList<>();
                for (ClientModule m : ModuleManager.getAllModules()) {
                    if (m.getName().toLowerCase().contains(searchQuery.toLowerCase())) {
                        mods.add(m);
                    }
                }
            } else {
                mods = ModuleManager.getModulesByCategory(categories[selectedCategoryIndex]);
            }

            int panelHeight = 280;
            int panelY = (this.height - panelHeight) / 2;
            int contentY = panelY + 25;
            int modStartY = contentY + 35;
            int visibleBottom = panelY + panelHeight - 10;

            clampScroll(mods.size(), visibleBottom - modStartY);
        }
    }

    private void clampScroll(int modCount, int visibleHeight) {
        int rows = (modCount + 1) / 2;
        int contentHeight = rows * ROW_HEIGHT;
        int maxScroll = Math.max(0, contentHeight - visibleHeight);

        if (scrollOffset > maxScroll) scrollOffset = maxScroll;
        if (scrollOffset < 0) scrollOffset = 0;
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (isSearching) {
            if (keyCode == KeyboardConstants.KEY_BACK && !searchQuery.isEmpty()) {
                searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
                return;
            }
            if (keyCode == KeyboardConstants.KEY_RETURN || keyCode == KeyboardConstants.KEY_ESCAPE || keyCode == 1) {
                isSearching = false;
                return;
            }
            if (typedChar >= 32 && typedChar < 127) {
                searchQuery += typedChar;
                return;
            }
        }

        if (keyCode == KeyboardConstants.KEY_H || keyCode == KeyboardConstants.KEY_ESCAPE || keyCode == 1) {
            if (!searchQuery.isEmpty()) {
                searchQuery = "";
                return;
            }
            this.mc.displayGuiScreen(null);
        }
    }

    public boolean doesGuiScreenPauseGame() {
        return false;
    }
}