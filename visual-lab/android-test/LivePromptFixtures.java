package com.white.anita;
final class LivePromptFixtures {
    static void expect(boolean yes){if(!yes)throw new AssertionError("Prompt fixture failed");}
    public static void main(String[] args){
        expect(LivePrompt.request("Bana İngilizce profesyonel bir prompt hazırlar mısın?"));
        expect(LivePrompt.request("Görsel için prompt yaz"));
        expect(!LivePrompt.request("Prompt nedir?"));
        expect(!LivePrompt.request("Bugün Galatasaray maçı var mı?"));
        expect(!LivePrompt.request("Prompt yazma"));
        expect(LivePrompt.show("Anita, bunu yazı olarak ver"));
        expect(!LivePrompt.show("Parlaklığı ayarla"));
        LivePrompt p=new LivePrompt();
        p.input("Bugün hava nasıl?");p.inputDone();p.output("Güneşli.");p.done();
        expect(p.take()==null&&p.last().isEmpty());
        p.input("Bir prompt hazırla");p.output("A realistic");p.output(" mirror selfie.");p.done();p.inputDone();
        expect("A realistic mirror selfie.".equals(p.take()));
        p.input("Teşekkürler");p.inputDone();p.output("Rica ederim");p.done();
        expect(p.take()==null&&"A realistic mirror selfie.".equals(p.last()));
        p.input("Prompt yaz");p.inputDone();p.output("Incomplete");p.discard();p.done();expect(p.take()==null);
        p.clear();expect(p.last().isEmpty());
        System.out.println("LivePromptFixtures OK");
    }
}