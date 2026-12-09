package com.darkere.crashutils.Screens;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public class GuiTools {
    public static boolean inArea(int x, int y, int posX, int posY, int posEX, int posEY) {
        return x > posX && x < posEX && y > posY && y < posEY;
    }

    public static void blit(GuiGraphicsExtractor graphics, CUTexture texture, int LocationX, int LocationY, DrawPosition position)
    {
        blit(graphics, texture, LocationX, LocationY, texture.Width,texture.Height,position);
    }
    public static void blit(GuiGraphicsExtractor graphics, CUTexture texture, int LocationX, int LocationY, int SizeX, int SizeY, DrawPosition position)
    {
        if(position == DrawPosition.Centered)
        {
            LocationX -= SizeX/2;
            LocationY -= SizeY/2;
        }
        graphics.blit(texture.identifier,LocationX,LocationY,LocationX + SizeX, LocationY + SizeY,texture.u0,texture.u1,texture.v0,texture.v1);
    }

}
