package us.mudkip989.mods.nbs_extensions.gui;

import com.mojang.blaze3d.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.*;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import org.apache.commons.lang3.mutable.MutableBoolean;
import us.mudkip989.mods.nbs_extensions.NBSExtensions;
import us.mudkip989.mods.nbs_extensions.gui.widget.SongListWidget;
import us.mudkip989.mods.nbs_extensions.sys.ExternalFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static us.mudkip989.mods.nbs_extensions.nbs.NBSLoad.loadNbs;

public class NBSScreen extends Screen {

    public EditBox searchBox;
    public SongListWidget songList;
    public Checkbox customFormat;

    private Stream<Path> files;
    private String search = "";
    private boolean custom;

    public NBSScreen() {
        super(Component.literal("NBS Songs"));
    }

    @Override
    protected void init() {
        custom = false;
        try {
            //files = Files.list(ExternalFile.NBS_FILES.getPath());
            files = Files.walk(ExternalFile.NBS_FILES.getPath(), 5);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


        songList = new SongListWidget(this.minecraft, this.width, this.height - 80, 40, this.width - 160, 20);
        customFormat = Checkbox.builder(Component.literal("Use Custom Format"), NBSExtensions.MC.font).pos(this.width/2 + 5, this.height - 28).onValueChange(new Checkbox.OnValueChange() {
            @Override
            public void onValueChange(Checkbox checkbox, boolean checked) {
                custom = checked;
            }
        }).build();
        searchBox = new EditBox(NBSExtensions.MC.font, width / 2 - 100, 10, 200, 20, Component.literal("Search")) {

            @Override
            public boolean charTyped(CharacterEvent input) {
                boolean test = super.charTyped(input);
                search = this.getValue() == null ? "" : this.getValue();
                refresh();
                return test;
            }



            @Override
            public boolean keyPressed(KeyEvent input) {
                boolean test = super.keyPressed(input);
                search = this.getValue() == null ? "" : this.getValue();
                refresh();
                return test;
            }
        };
        files.filter(p -> p.toFile().getName().endsWith(".nbs")).forEach(p -> {
            songList.add(
                    new StringWidget(0, 20, Component.nullToEmpty(p.toFile().getName()), NBSExtensions.MC.font),
                    Button.builder(Component.literal("Import"), button -> {
                                if (NBSExtensions.MC.player != null && NBSExtensions.MC.player.isCreative()) {
                                    loadNbs(p.toFile(), custom);
                                }
                            }
                    ).bounds(20, 20, 40, 20).build()
            );
        });


        addRenderableWidget(songList);
        addRenderableWidget(searchBox);
        addRenderableWidget(customFormat);
        addRenderableWidget(Button.builder(Component.literal("Open NBS Folder"), button -> Blaze3D.openPath(ExternalFile.NBS_FILES.getPath())).bounds(width / 2 - 100 - 5, this.height - 29, 100, 20).build());
    }

    private void refresh() {
        removeWidget(songList);
        try {
            //files = Files.list(ExternalFile.NBS_FILES.getPath());
            files = Files.walk(ExternalFile.NBS_FILES.getPath(), 5);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        songList = new SongListWidget(this.minecraft, this.width, this.height - 80, 40, this.width - 160, 20);
        files.filter(p -> p.toFile().getName().endsWith(".nbs") && p.toFile().getName().toLowerCase().contains(search.toLowerCase())).forEach(p -> {
            songList.add(new StringWidget(0, 20, Component.nullToEmpty(p.toFile().getName()), NBSExtensions.MC.font), Button.builder(Component.literal("Import"), button -> {
                if (NBSExtensions.MC.player != null && NBSExtensions.MC.player.isCreative()) {
                    loadNbs(p.toFile(), custom);
                }

            }).bounds(20, 20, 40, 20).build());

        });
        addRenderableWidget(songList);
    }

    private Stream<Path> RecursiveFileList(){

        return null;
    }

    private static Stream<String> streamFileNames(Collection<Path> paths) {
        return paths.stream().map(Path::getFileName).map(Path::toString);
    }

    protected static void copySongs(Minecraft client, List<Path> srcPaths, Path destPath) {
        MutableBoolean mutableBoolean = new MutableBoolean();
        srcPaths.forEach((src) -> {
            try (Stream<Path> stream = Files.walk(src)) {
                stream.forEach((toCopy) -> {
                    try {
                        Util.copyBetweenDirs(src.getParent(), destPath, toCopy);
                    } catch (IOException iOException) {
                        NBSExtensions.LOGGER.warn("Failed to copy nbs file from {} to {}", toCopy, destPath, iOException);
                        mutableBoolean.setTrue();
                    }
                });
            } catch (IOException var8) {
                NBSExtensions.LOGGER.warn("Failed to copy nbs file from {} to {}", src, destPath);
                mutableBoolean.setTrue();
            }
        });
        if (mutableBoolean.isTrue()) {
            SystemToast.add(client.gui.toastManager(), SystemToast.SystemToastId.PACK_COPY_FAILURE, Component.literal("Failed to copy songs"), Component.literal(destPath.toString()));
        }

    }



    @Override
    public void onFilesDrop(List<Path> paths) {
        if (this.minecraft == null) return;
        String string = streamFileNames(paths).collect(Collectors.joining(", "));
        this.minecraft.setScreenAndShow(new ConfirmScreen((confirmed) -> {
            if (confirmed) {
                ArrayList<Path> nbsFiles = new ArrayList<>();
                for (Path path : paths) {
                    if (path.toString().endsWith(".nbs")) {
                        nbsFiles.add(path);
                    }
                }

                if (!nbsFiles.isEmpty()) {
                    copySongs(this.minecraft, nbsFiles, ExternalFile.NBS_FILES.getPath());
                    this.refresh();
                }
            }

            this.minecraft.setScreenAndShow(this);
        }, Component.literal("Do you want to add the following song(s)?"), Component.literal(string)));
    }
}


