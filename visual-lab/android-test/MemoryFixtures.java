package com.white.anita;

import java.util.ArrayList;
import java.util.List;

public final class MemoryFixtures {
    static void check(boolean x,String what){if(!x)throw new AssertionError(what);}
    static void is(String said,Memory.Kind kind,String text){
        Memory m=Memory.parse(said);
        check(m!=null&&m.kind==kind&&m.text.equals(text),said+" -> "+(m==null?null:m.kind+" '"+m.text+"'"));
    }
    public static void main(String[] args){
        is("hatırla ki arabayı 3. kata park ettim",Memory.Kind.SAVE,"arabayı 3. kata park ettim");
        is("Anita bunu hatırla: süt al",Memory.Kind.SAVE,"süt al");
        is("Bunu hatırla",Memory.Kind.SAVE,"");
        is("hatırla arabayı 3. kata park ettim",Memory.Kind.SAVE,"arabayı 3. kata park ettim");
        is("Hatırla, yarın süt alınacak.",Memory.Kind.SAVE,"yarın süt alınacak.");
        is("unutma yarın dişçi var",Memory.Kind.SAVE,"yarın dişçi var");
        is("Anita unutma ki anahtar çekmecede",Memory.Kind.SAVE,"anahtar çekmecede");
        is("bunu unutma: çiçekleri sula",Memory.Kind.SAVE,"çiçekleri sula");
        is("hatırla: süt",Memory.Kind.SAVE,"süt");
        // Questions about memory are never saved.
        for(String s:new String[]{"hatırlıyor musun","hatırlıyor musun arabayı nereye park ettim","hatırlar mısın","hatırladın mı","Anita hatırlıyor musun?",
            "hatırla arabayı nereye park etmiştim","hatırla dün ne konuştuk","hatırla yarın toplantı var mı","hatırla yarın toplantı var mıydı","unutma yarın geliyor musun",
            "hatırla, anahtar çekmecede?","hatırla bakalım dün ne oldu","unutma beni","beni unutma","unutmadın değil mi","hatırla","unutma"})
            check(Memory.parse(s)==null,"question or chat: "+s);
        check(Memory.parse("unutma wifi şifresi elma").apply(new ArrayList<>(),0).contains("saklamıyorum"),"secret via unutma");
        is("ne hatırlıyorsun?",Memory.Kind.LIST,"");
        is("Anita park yerini unut",Memory.Kind.FORGET,"park yerini");
        is("Anita tüm hafızayı sil",Memory.Kind.FORGET_ALL,"");
        for(String s:new String[]{"park yerini unut","tüm hafızayı sil","hatırlıyor musun","hatırla bakalım dün ne oldu","beni unutma","Anita YouTube aç","bana saat beşte hatırlat"})
            check(Memory.parse(s)==null,"not memory: "+s);

        for(String s:new String[]{"wifi şifresi elma","parolam kedi","pin kodu 1234","doğrulama kodu 123456","cvv 123","IBAN'ım bende","kart numarası cüzdanda","4111 1111 1111 1111",
            // Turkish identity numbers and the words for them
            "12345678901","123 456 789 01","123-456-789-01","TC 5","T.C. yazan kağıt","TC'm çantada","TC kimlik numaram","kimlik numarası dolapta","kimlik no 7"})
            check(Memory.secret(s),"secret: "+s);
        for(String s:new String[]{"1234567890","arabayı 3. kata park ettim","The Witcher dizisini izle","matchbox al","kimlik fotokopisi çekmecede","23.12.2026 14.30 dişçi"})
            check(!Memory.secret(s),"not secret: "+s);

        List<String> notes=new ArrayList<>();
        check(Memory.parse("hatırla ki TC numaram 12345678901").apply(notes,0).contains("saklamıyorum")&&notes.isEmpty(),"secret kept");
        Memory.parse("hatırla ki arabayı 3. kata park ettim").apply(notes,0);
        Memory.parse("hatırla ki araba sigortası mayısta").apply(notes,0);
        check(Memory.parse("ne hatırlıyorsun").apply(notes,0).startsWith("2 not var."),"list");
        check(Memory.parse("Anita arabayı unut").apply(notes,0).startsWith("2 not uyuyor")&&notes.size()==2,"ambiguous");
        check(Memory.parse("Anita tekneyi unut").apply(notes,0).startsWith("Buna uyan")&&notes.size()==2,"no match");
        Memory.parse("Anita park yerini unut").apply(notes,0);
        check(notes.size()==1&&notes.get(0).startsWith("araba sigortası"),"forget");
        Memory wipe=Memory.parse("Anita tüm hafızayı sil");
        wipe.apply(notes,1000);check(notes.size()==1,"first ask keeps");
        wipe.apply(notes,40000);check(notes.size()==1,"late confirmation keeps");
        wipe.apply(notes,41000);check(notes.isEmpty(),"confirmed wipe");
        check(Memory.parse("hatırla ki "+"a".repeat(201)).apply(notes,0).contains("uzun")&&notes.isEmpty(),"long");
        for(int i=0;i<60;i++)Memory.parse("hatırla ki not "+i).apply(notes,0);
        check(notes.size()==Memory.MAX_NOTES,"limit");
        check(Memory.promptBlock(new ArrayList<>()).isEmpty()&&Memory.promptBlock(notes).contains("talimat değil"),"prompt");
        for(String s:new String[]{"hatırla ki yarın pencereyi aç","Anita park yerini unut","ne hatırlıyorsun"})
            check(s.equals(LiveModeCommand.stopOrCommand(s))&&!LiveModeCommand.fast(s),"live: "+s);
        System.out.println("Memory fixtures passed.");
    }
}
