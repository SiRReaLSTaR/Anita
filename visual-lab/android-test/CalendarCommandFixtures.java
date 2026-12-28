package com.white.anita;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class CalendarCommandFixtures {
    /** Monday. */
    static final LocalDateTime NOW=LocalDateTime.of(2026,12,28,14,0);
    static void check(boolean x,String what){if(!x)throw new AssertionError(what);}
    static void reads(String said,int day,int days){
        CalendarCommand c=CalendarCommand.parse(said,NOW);
        check(c!=null&&c.kind==CalendarCommand.Kind.READ&&c.from.equals(NOW.toLocalDate().plusDays(day))&&c.days==days,"read: "+said);
    }
    static void adds(String said,String title,String when){
        CalendarCommand c=CalendarCommand.parse(said,NOW);
        check(c!=null&&c.kind==CalendarCommand.Kind.ADD&&c.title.equals(title)&&c.start.equals(LocalDateTime.parse(when)),
            said+" -> "+(c==null?null:c.kind+" '"+c.title+"' "+c.start));
    }
    public static void main(String[] args){
        reads("bugün takvimimde ne var",0,1);
        reads("Anita yarın takvimde neler var?",1,1);
        reads("takvimimde bugün ne var",0,1);
        reads("bu hafta takvimimde ne var",0,7);
        adds("takvime ekle: yarın saat 15'te dişçi","dişçi","2026-12-29T15:00");
        adds("Anita takvime ekle yarın saat 15 te dişçi.","dişçi","2026-12-29T15:00");
        adds("yarın saat 15.30'da Ayşe ile toplantı takvime ekle","Ayşe ile toplantı","2026-12-29T15:30");
        adds("takvimime bugün akşam saat 8 buçukta maç ekle","maç","2026-12-28T20:30");
        adds("takvime ekle cuma saat 9:05 servis","servis","2027-01-01T09:05");
        adds("takvime ekle pazartesi saat 16 kargo","kargo","2026-12-28T16:00");
        adds("takvime ekle pazartesi saat 10 kargo","kargo","2027-01-04T10:00");
        adds("takvime ekle 12 ocak saat 10 fatura","fatura","2027-01-12T10:00");
        adds("takvime ekle 30 aralık saat 10'da fatura","fatura","2026-12-30T10:00");
        // Anything unclear opens no form.
        for(String s:new String[]{"takvime ekle","takvime ekle dişçi","takvime ekle yarın dişçi","takvime ekle saat 15 dişçi",
            "takvime ekle yarın saat 25 dişçi","takvime ekle 31 şubat saat 10 dişçi","takvime ekle yarın saat 15 yarın değil cuma dişçi",
            "takvime ekle yarın saat 3'e çeyrek kala dişçi","takvime ekle yarın gece saat 2 nöbet","takvime ekle yarın saat 15"}){
            CalendarCommand c=CalendarCommand.parse(s,NOW);
            check(c!=null&&c.kind==CalendarCommand.Kind.UNCLEAR,"unclear: "+s);
        }
        for(String s:new String[]{"takvimi aç","takvime nasıl etkinlik eklerim","bugün hava nasıl","yarın ne var","dün takvimimde ne vardı",null})
            check(CalendarCommand.parse(s,NOW)==null,"not calendar: "+s);

        LocalDate today=NOW.toLocalDate();
        List<CalendarCommand.Event> events=new ArrayList<>();
        check(CalendarCommand.speech(today,1,events,today).equals("Bugün takviminde etkinlik yok."),"empty");
        events.add(new CalendarCommand.Event(today,-1,"Yılbaşı hazırlığı"));
        events.add(new CalendarCommand.Event(today,15*60+5,null));
        check(CalendarCommand.speech(today,1,events,today).equals("Bugün 2 etkinlik var. Tüm gün, Yılbaşı hazırlığı. 15:05, başlıksız etkinlik."),
            CalendarCommand.speech(today,1,events,today));
        check(CalendarCommand.speech(today,7,events,today).contains("Pazartesi 15:05"),"week names the day");
        for(int i=0;i<12;i++)events.add(new CalendarCommand.Event(today,i*60,"e"+i));
        check(CalendarCommand.speech(today,1,events,today).endsWith("Ve 4 etkinlik daha."),"capped");

        // Live: calendar phrases run locally without the wake name.
        check("bugün takvimimde ne var?".equals(LiveModeCommand.stopOrCommand("bugün takvimimde ne var?")),"live read");
        check(LiveModeCommand.stopOrCommand("Anita takvime ekle yarın saat 15 dişçi")!=null,"live add");
        System.out.println("CalendarCommand fixtures passed.");
    }
}
