package com.white.anita;

/** Where up to three cards go: 0 right, 1 left, 2 bottom centre. Pure arithmetic in pixels. */
final class CardSlots {
    static final int COUNT=3,BOTTOM=2;
    /** Cards shown at once; raise up to COUNT to use the left and bottom slots again. */
    static final int LIMIT=1;
    /** First empty slot (opened 0), otherwise the one opened longest ago. */
    static int pick(long[] opened){
        int oldest=0;
        for(int i=0;i<opened.length;i++){if(opened[i]==0)return i;if(opened[i]<opened[oldest])oldest=i;}
        return oldest;
    }
    /** {x, top, bottom} of the space a card may fill, moved above or below the avatar square if they would overlap. */
    static int[] place(int slot,int screenW,int screenH,int width,int margin,int avatarX,int avatarY,int avatarSide){
        int x=slot==0?screenW-width-margin:slot==1?margin:(screenW-width)/2;
        int max=slot==BOTTOM?screenH*45/100:screenH*3/4;
        int top=slot==BOTTOM?screenH-margin-max:screenH/8,bottom=top+max;
        if(avatarX<x+width&&avatarX+avatarSide>x&&avatarY<bottom&&avatarY+avatarSide>top){
            int above=avatarY-margin,below=avatarY+avatarSide+margin;
            if(above-margin>screenH-margin-below){bottom=above;top=slot==BOTTOM?Math.max(margin,bottom-max):Math.max(margin,Math.min(screenH/8,bottom-max));}
            else{top=below;bottom=Math.min(screenH-margin,top+max);}
        }
        return new int[]{x,top,bottom};
    }
}
