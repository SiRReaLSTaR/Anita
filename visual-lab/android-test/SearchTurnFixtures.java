package com.white.anita;
final class SearchTurnFixtures {
    static void expect(boolean yes){if(!yes)throw new AssertionError("Search fixture failed");}
    static final String ANSWER="Dolar bugün yaklaşık elli bir lira seviyesinde işlem görüyor, gün içinde az yükseldi.";
    static String said(String text){SearchTurn t=new SearchTurn();t.suggestions("<div/>");t.spoken(text);SearchTurn.Result r=t.take();return r==null?null:r.text;}
    static SearchTurn filled(){
        SearchTurn t=new SearchTurn();
        t.query("dolar kuru");t.source("Akbank","https://example.com/a");t.suggestions("<div>öneri</div>");
        t.spoken(ANSWER);
        return t;
    }
    public static void main(String[] args){
        SearchTurn t=filled();
        t.source("Akbank","https://example.com/a");t.source("Düz","http://example.com/b");t.source("Betik","javascript:alert(1)");t.source("","https://example.com/c");
        SearchTurn.Result r=t.take();
        expect(r!=null&&"dolar kuru".equals(r.query)&&ANSWER.equals(r.text)&&"<div>öneri</div>".equals(r.html));
        expect(r.sources.size()==2&&"Akbank".equals(r.sources.get(0).title)&&"https://example.com/c".equals(r.sources.get(1).url));
        expect("Kaynak".equals(r.sources.get(1).title));
        expect(t.take()==null);

        // The card fills while the reply arrives: peek keeps the data and the turn number.
        t=filled();SearchTurn.Result first=t.peek();t.spoken(" Devamı.");SearchTurn.Result more=t.peek();
        expect(first.turn==more.turn&&more.text.endsWith("Devamı.")&&t.take().turn==first.turn);
        expect(t.peek()==null&&filled().peek()!=null);
        t.suggestions("<div/>");t.spoken(ANSWER);expect(t.peek().turn!=first.turn);
        t.suppress();expect(t.peek()==null);
        expect(filled().peek().turn!=filled().peek().turn);

        // A searched reply needs at least 60 characters.
        expect(ANSWER.equals(said(ANSWER))&&said("Merhaba, nasılsın?")==null&&said(new String(new char[59]).replace('\0','x'))==null&&said(new String(new char[60]).replace('\0','x'))!=null);
        // Leading filler never reaches the card, and does not count towards the length.
        expect(ANSWER.equals(said("Hemen bakıyorum. "+ANSWER))&&ANSWER.equals(said("Tabii, hemen kontrol ediyorum... "+ANSWER))&&ANSWER.equals(said("Bir saniye. Şimdi araştırıyorum: "+ANSWER)));
        expect(said("Hemen bakıyorum. Kısa bir cevap.")==null);
        // Words that only look like filler stay.
        String kept="Bakıyorum da hava bugün oldukça güzel görünüyor, dışarı çıkmak için uygun bir gün.";expect(kept.equals(said(kept)));

        // A chat reply without search data never gets a card, however long; search data arriving late opens it.
        t=new SearchTurn();t.spoken(ANSWER);expect(t.peek()==null);t.suggestions("<div/>");expect(ANSWER.equals(t.take().text));
        t=new SearchTurn();t.spoken(ANSWER);expect(t.take()==null);

        t=filled();t.clear();expect(t.take()==null);
        // A prompt card wins the turn, even if search data keeps arriving; the next turn is normal.
        t=filled();t.suppress();t.spoken("devam");expect(t.take()==null);
        t.suggestions("<div/>");t.spoken(ANSWER);expect(ANSWER.equals(t.take().text));

        // Prompt delivered after turnComplete must not swallow the next search.
        t=filled();t.take();t.suppress();t.suggestions("<div/>");t.spoken(ANSWER);expect(t.take()!=null);

        t=filled();t.suggestions(new String(new char[100001]).replace('\0','x'));expect("<div>öneri</div>".equals(t.take().html));
        t=filled();t.spoken(new String(new char[24001]).replace('\0','x'));expect(t.take()==null);
        t=filled();for(int i=0;i<9;i++)t.source("s"+i,"https://example.com/"+i);expect(t.take().sources.size()==5);
    }
}
