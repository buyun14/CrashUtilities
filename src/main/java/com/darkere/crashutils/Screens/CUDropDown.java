package com.darkere.crashutils.Screens;

import com.darkere.crashutils.Screens.Types.DropDownType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static com.darkere.crashutils.Translations.text;

public class CUDropDown {
    private List<String> allOptions;
    private List<String> options = new ArrayList<>();
    private String selected = "";
    private int posX;
    private int posY;
    private int width;
    private boolean expanded;
    private boolean alwaysExpanded;
    private List<FillMany.Text> strings;
    private final int height = 11;
    final EditBox widget;
    private boolean isEnabled = false;
    String oldFilter = "";
    CUScreen parent;
    DropDownType type;
    int fitOnScreen = 17;
    private int currentOffset = 0;
    private int maxOffset;
    private boolean variableLength = false;
    private final int defaultXRenderOffset;
    private final int defaultYRenderOffset;
    boolean sortByname = false;
    boolean allOption;

    public CUDropDown(DropDownType type, CUScreen parent, List<String> options, String selected, int defaultXRenderOffset, int defaultYRenderOffset, int width) {
        this.type = type;
        this.parent = parent;
        this.allOptions = options == null ? new ArrayList<>() : new ArrayList<>(options);
        if (!allOptions.contains(selected)) allOptions.add(selected);
        this.selected = selected;
        allOption = selected.equals("all");
        this.defaultXRenderOffset = defaultXRenderOffset;
        this.defaultYRenderOffset = defaultYRenderOffset;
        this.posX = parent.centerX + defaultXRenderOffset + 1;
        this.posY = parent.centerY + defaultYRenderOffset + 1;
        this.options.addAll(allOptions);
        this.options.remove(selected);
        if (width == 0) {
            variableLength = true;
            updateWidth();
        } else {
            this.width = width;
        }
        widget = new EditBox(Minecraft.getInstance().font, this.posX, this.posY, this.width, height, Component.literal(label(selected)));
        widget.setValue(label(selected));
        widget.moveCursorToStart(false);
        maxOffset = this.options.size() - fitOnScreen;
        if (maxOffset < 0) maxOffset = 0;

    }

    public void setFitOnScreen(int fitOnScreen) {
        this.fitOnScreen = fitOnScreen;
    }

    public void render(GuiGraphicsExtractor guiGraphics, int centerX, int centerY) {
        if (!isEnabled) return;
        guiGraphics.pose().pushMatrix();
        posX = centerX + defaultXRenderOffset + 1;
        posY = centerY + defaultYRenderOffset + 1;
        List<FillMany.ColoredRectangle> list = new ArrayList<>();
        strings = new ArrayList<>();
        if (!expanded) {
            String selectedLabel = label(selected);
            if (!selectedLabel.equals(widget.getValue())) {
                widget.setValue(selectedLabel);
                widget.moveCursorToStart(false);
            }
        }
        widget.extractRenderState(guiGraphics, posX, posY, 0);

        if (expanded) {
            boolean colored = false;
            int fits = Math.min(fitOnScreen, options.size());
            list.add(new FillMany.ColoredRectangle(posX - 1, posY, posX, posY + fits * height + height, -6250336));
            list.add(new FillMany.ColoredRectangle(posX + width, posY, posX + width + 1, posY + fits * height + height, -6250336));
            if (maxOffset > 0) {
                float percent = (float) currentOffset / (float) maxOffset;
                int pos = (int) (percent * (height * fits - height));
                list.add(new FillMany.ColoredRectangle(posX + width, posY + height + pos, posX + width + 1, posY + height + pos + height, -1));
            }
            for (int i = 0; i < fits; i++) {
                list.add(new FillMany.ColoredRectangle(posX, posY + (i + 1) * height, posX + width, posY + (i + 1) * height + height, colored ? 0xFF686868 : 0xFFA8A8A8));
                strings.add(new FillMany.Text(posX + 4, posY + (i + 1) * height + 2, label(options.get(i + currentOffset)), -1));
                colored = !colored;
            }
        }
        FillMany.fillMany(guiGraphics, list);
        FillMany.drawStrings(guiGraphics, Minecraft.getInstance().font, strings);
        guiGraphics.pose().popMatrix();
    }

    public void setSortByName(boolean sortByname) {
        this.sortByname = sortByname;
    }

    public void updateFilter() {
        if (!isEnabled) return;
        String filter = widget.getValue().toLowerCase(Locale.ROOT);
        options.clear();
        options.addAll(allOptions);
        if (allOption && !options.contains("all")) options.add("all");
        if (!filter.equals("all") && !filter.equals(label("all").toLowerCase(Locale.ROOT))) {
            options.removeIf(option -> {
                String label = label(option).toLowerCase(Locale.ROOT);
                if (option.startsWith("[")) {
                    option = option.substring(option.indexOf("]") + 2);
                }
                option = option.toLowerCase(Locale.ROOT);
                return !label.startsWith(filter) && !option.startsWith(filter) && !StringUtils.substringAfter(option, ":").startsWith(filter);
            });
        }
        maxOffset = options.size() - fitOnScreen;
        if (sortByname) {
            options.sort(String::compareTo);
        }
        if (maxOffset < 0) maxOffset = 0;
        if (currentOffset > maxOffset) currentOffset = maxOffset;
        if (variableLength) {
            updateWidth();
        }
    }

    public void setAlwaysExpanded() {
        this.alwaysExpanded = true;
        this.setFitOnScreen(16);
        this.setSortByName(false);
        setExpanded(true);
    }

    private void updateWidth() {
        if (!allOptions.isEmpty()) {
            var font = Minecraft.getInstance().font;
            width = allOptions.stream().map(this::label).mapToInt(font::width).max().orElse(0) + 8;
        } else {
            width = 30;
        }
        if (widget != null)
            widget.setWidth(width);
    }

    private String label(String option) {
        if (option.equals("all")) return text("gui.all").getString();
        if (option.isEmpty()) return text("gui.none").getString();
        String id = option.toLowerCase(Locale.ROOT);
        return switch (type) {
            case RENDERTYPES -> text("gui.map.mode." + id).getString();
            case SELECTOR -> text("gui.list." + id).getString();
            default -> option;
        };
    }

    public void updateOptions(List<String> strings) {
        this.allOptions = strings;
        updateFilter();
    }

    public void setFilter(String filter) {
        widget.setValue(filter);
        updateFilter();
    }

    public void setExpanded(boolean expanded) {
        if (!alwaysExpanded) {
            this.expanded = expanded;
            widget.setFocused(expanded);
            widget.setEditable(expanded);
        } else {
            this.expanded = true;
            widget.setFocused(true);
            widget.setEditable(true);
        }

    }

    public boolean isMouseOver(int mx, int my) {
        return GuiTools.inArea(mx, my, posX, posY + height, posX + width, posY + strings.size() * height + height);
    }

    public boolean checkClick(int x, int y) {
        if (!isEnabled) return false;
        if (alwaysExpanded) {
            if (GuiTools.inArea(x, y, posX, posY, posX + width, posY + height)) {
                setExpanded(true);
                oldFilter = widget.getValue();
                widget.setValue("");
                updateFilter();
            }
        }
        if (expanded) {
            if (!GuiTools.inArea(x, y, posX, posY + height, posX + width, posY + strings.size() * height + height)) {
                setExpanded(false);
                this.currentOffset = 0;
                if (widget.getValue().isEmpty()) widget.setValue(oldFilter);
                if (alwaysExpanded) return false;
                return true;
            } else {
                int se = y - posY;
                se /= 11;
                if (options.size() >= se) {
                    if (!alwaysExpanded) {
                        if (!selected.isEmpty() && !options.contains(selected)) {
                            options.add(selected);
                        }
                        selected = options.get(se - 1 + currentOffset);
                        widget.setValue(label(selected));
                        options.remove(selected);
                        parent.updateSelection(type, selected);
                    } else {
                        parent.updateSelection(type, options.get(se - 1));
                    }
                    setExpanded(false);
                    this.currentOffset = 0;
                    return true;
                }
            }
        } else {
            if (GuiTools.inArea(x, y, posX, posY, posX + width, posY + height)) {
                setExpanded(true);
                oldFilter = widget.getValue();
                widget.setValue("");
                updateFilter();

                return true;
            }
        }
        return false;
    }

    public boolean isEnabled() {
        return isEnabled;
    }

    public void setEnabled(boolean enabled) {
        isEnabled = enabled;
    }


    public boolean scroll(double mx, double my, double delta) {
        if (!isEnabled) return false;
        if (GuiTools.inArea((int) mx, (int) my, posX, posY + height, posX + width, posY + strings.size() * height + height)) {
            if (maxOffset > 0) {
                if (delta < 0) {
                    if (currentOffset < maxOffset) {
                        currentOffset++;
                    }
                } else {
                    if (currentOffset > 0) {
                        currentOffset--;
                    }
                }
            }
            return true;
        }
        return false;
    }
}
