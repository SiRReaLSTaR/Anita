package com.white.anita;
final class CardSlotsFixtures {
    static void expect(boolean yes){if(!yes)throw new AssertionError("Card slot fixture failed");}
    static boolean overlaps(int[] b,int w,int ax,int ay,int side){return ax<b[0]+w&&ax+side>b[0]&&ay<b[2]&&ay+side>b[1];}
    public static void main(String[] args){
        // Right, left, bottom; a fourth card replaces the oldest; a closed card's slot is reused.
        expect(CardSlots.pick(new long[]{0,0,0})==0&&CardSlots.pick(new long[]{5,0,0})==1&&CardSlots.pick(new long[]{5,6,0})==2);
        expect(CardSlots.pick(new long[]{5,6,7})==0&&CardSlots.pick(new long[]{9,6,7})==1&&CardSlots.pick(new long[]{9,0,7})==1);
        // With a limit of one, every new card takes the right slot.
        long[] one=new long[CardSlots.LIMIT];expect(CardSlots.LIMIT==1&&CardSlots.pick(one)==0);one[0]=4;expect(CardSlots.pick(one)==0);
        // Landscape 1280x800, avatar away from every card: the preferred places.
        int[] r=CardSlots.place(0,1280,800,260,8,600,100,130),l=CardSlots.place(1,1280,800,260,8,600,100,130),b=CardSlots.place(2,1280,800,260,8,100,100,130);
        expect(r[0]==1012&&r[1]==100&&r[2]==700&&l[0]==8&&b[0]==510&&b[2]==792&&b[1]==432);
        // Default avatar (right edge, upper part): the right card moves below it.
        r=CardSlots.place(0,1280,800,260,8,1134,121,130);expect(r[1]==259&&r[2]==792);
        // No screen size or avatar position makes them overlap, and every card keeps usable space.
        for(int[] s:new int[][]{{1280,800},{800,1280}})for(int slot=0;slot<CardSlots.COUNT;slot++)
            for(int x=0;x<=s[0]-130;x+=10)for(int y=0;y<=s[1]-130;y+=10){
                int[] band=CardSlots.place(slot,s[0],s[1],260,8,x,y,130);
                expect(!overlaps(band,260,x,y,130)&&band[1]>=0&&band[2]<=s[1]&&band[2]-band[1]>=200);
            }
        // On a tablet in either orientation the three columns do not collide.
        for(int w:new int[]{1280,800}){
            int[] right=CardSlots.place(0,w,900,260,8,0,0,0),left=CardSlots.place(1,w,900,260,8,0,0,0),low=CardSlots.place(2,w,900,260,8,0,0,0);
            expect(left[0]+260<=low[0]&&low[0]+260<=right[0]);
        }
    }
}
