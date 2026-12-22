package us.mudkip989.mods.nbs_extensions.gui.widget;

import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.narration.NarratableEntry;


import java.util.*;

public class SongListWidget extends ContainerObjectSelectionList<SongListWidget.Entry> {
    public static final int SPACING = 3;

    public final int rowWidth;
    public final int rowHeight;

    public SongListWidget(Minecraft mc, int w, int h, int y, int rowWidth, int rowHeight) {
        super(mc, w, h, y, rowHeight + SPACING);
        this.rowWidth = rowWidth;
        this.rowHeight = rowHeight;
    }

    public void add(AbstractWidget... widgets) {
        if (widgets.length == 0) return;

        var grid = new GridLayout();
        grid.columnSpacing(SPACING);
        var adder = grid.createRowHelper(widgets.length);

        int width = (this.rowWidth - ((widgets.length - 1) * SPACING));
        int count = 0;

        for (var widget: widgets){
            if(widget.getWidth() != 0){
                width -= widget.getWidth();
            } else {
                count++;
            }
        }

        for (var widget : widgets) {
            if (widget.getWidth() == 0){
                widget.setSize(width / count, this.rowHeight);
            }
            adder.addChild(widget);
        }


        grid.arrangeElements();

        this.addEntry(new us.mudkip989.mods.nbs_extensions.gui.widget.SongListWidget.Entry(grid));
    }


    @Override
    public int getRowWidth() {
        return rowWidth;
    }

    @Override
    protected int scrollBarX() {
        return this.width - 6;
    }

    @Override
    protected void extractListBackground(GuiGraphicsExtractor graphics) {

    }




    public static class Entry extends ContainerObjectSelectionList.Entry<us.mudkip989.mods.nbs_extensions.gui.widget.SongListWidget.Entry> {
        private final GridLayout widget;
        private final List<AbstractWidget> children = new ArrayList<>();

        public Entry(GridLayout widget) {
            this.widget = widget;
            widget.visitWidgets(children::add);
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return this.children;
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return this.children;
        }


        @Override
        public void extractContent(GuiGraphicsExtractor context, int mouseX, int mouseY, boolean hovered, float tickDelta) {
//            this.widget.setPosition(x - 3, y);
            this.widget.setPosition(getContentX() - 3, getContentY());

            this.widget.arrangeElements();


            this.widget.visitWidgets(c -> c.extractRenderState(context, mouseX, mouseY, tickDelta));
        }

//c.render(context, mouseX, mouseY, tickDelta)

    }
}