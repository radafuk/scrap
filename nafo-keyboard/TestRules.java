import static android.text.InputType.*;
import helium314.keyboard.nafo.EditorPolicy;
import helium314.keyboard.nafo.Rules;
import java.util.*;
public class TestRules {
    static int n;
    static void check(boolean yes) {n++; if (!yes) throw new AssertionError(n);}
    public static void main(String[] args) {
        Rules r=new Rules();
        for (int mask=0; mask<16; mask++) {
            char[] chars="nafo".toCharArray();
            for (int i=0;i<4;i++) if ((mask & (1<<i))!=0) chars[i]=Character.toUpperCase(chars[i]);
            String typed=new String(chars);
            check(typed.equals(r.literal(typed,false)));
            check(("Nafo".equals(typed)?"nafo":typed).equals(r.literal(typed,true)));
            check(r.literal(typed.replace('f','t').replace('F','T'),false)==null);
        }
        for (String other:new String[]{null,"","naf","nafox","xnafo","NATO","Nato","nato"})
            check(r.literal(other,true)==null);
        Locale en=Locale.ENGLISH;
        List<Locale> none=Collections.emptyList();
        int web=TYPE_CLASS_TEXT|TYPE_TEXT_VARIATION_WEB_EDIT_TEXT|TYPE_TEXT_FLAG_CAP_SENTENCES
                 |TYPE_TEXT_FLAG_MULTI_LINE|TYPE_TEXT_FLAG_AUTO_CORRECT;
        check(EditorPolicy.allows(web,false,false));
        check(EditorPolicy.allows(TYPE_CLASS_TEXT|TYPE_TEXT_VARIATION_WEB_EDIT_TEXT,false,false));
        check(EditorPolicy.allows(TYPE_CLASS_TEXT,false,false));
        check(!EditorPolicy.allows(web,true,false));
        check(!EditorPolicy.allows(web,false,true));
        check(!EditorPolicy.allows(web|TYPE_TEXT_FLAG_NO_SUGGESTIONS,false,false));
        check(!EditorPolicy.allows(web|TYPE_TEXT_FLAG_CAP_CHARACTERS,false,false));
        for (int variation : new int[]{TYPE_TEXT_VARIATION_URI,TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
                TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS,TYPE_TEXT_VARIATION_PASSWORD,
                TYPE_TEXT_VARIATION_WEB_PASSWORD,TYPE_TEXT_VARIATION_VISIBLE_PASSWORD})
            check(!EditorPolicy.allows(TYPE_CLASS_TEXT|variation,false,false));
        check(!EditorPolicy.allows(TYPE_CLASS_NUMBER,false,false));
        check(!EditorPolicy.allows(TYPE_CLASS_PHONE,false,false));
        for(String word:new String[]{"Russia","russia"}){
            String before=word.equals("Russia")?word:" "+word;
            String result=EditorPolicy.allows(web,false,false)&&r.candidate(word,word.equals("Russia"),' ')
                ?r.pick(word,en,none,before):null;
            check(result!=null&&!result.equals("Russia"));
        }
        check(!r.candidate("Russia",false,' '));
        check(!r.candidate("RUSSIA",true,' '));
        check(!r.candidate("russias",true,' '));
        check(!r.candidate("putin",true,'@'));
        check(!r.candidate("russia",true,'/'));
        check(r.candidate("Russia",true,'.'));
        check(r.candidate("russia",false,' '));
        for (String prefix:new String[]{"@","#","/","_","x","."})
            check(r.pick("russia",en,none,prefix+"russia")==null);
        check(r.pick("Russia",Locale.GERMAN,none,"Russia")==null);
        check(r.pick("Russia",Locale.GERMAN,Arrays.asList(en),"Russia")!=null);
        check("росія".equals(r.pick("Росія",Locale.forLanguageTag("uk"),none,"Росія")));
        check("trump".equals(r.pick("Trump",en,none," Trump")));
        for(String word:new String[]{"russia","putin","kremlin","muscovy"}){
            String prev=null;
            for(int i=0;i<1000;i++){
                String s=r.pick(word,en,none," "+word);
                check(s!=null&&!s.equals(prev));prev=s;
            }
        }
        for(String suffix:new String[]{"","n","ns"}){
            for(String base:new String[]{"ruzzia","ruZZia","ruSSia","ᵣussia"}){
                String literal=base+suffix;
                check(literal.equals(r.literal(literal,false)));
                if (literal.startsWith("r")) {
                    String capital="R"+literal.substring(1);
                    check(literal.equals(r.literal(capital,true)));
                    check(capital.equals(r.literal(capital,false)));
                }
            }
        }
        for(String word:new String[]{"Russia","russia","Russian","russian","russians","Russians","Prussian","ruzzianx","xruzzian"})
            check(r.literal(word,true)==null);
        for(String suffix:new String[]{"","s"}){
            String word="russian"+suffix;
            Set<String> outputs=new HashSet<>(Arrays.asList("ruzzian"+suffix,"ruZZian"+suffix,"ruSSian"+suffix,"ᵣussian"+suffix));
            check(r.candidate(word,false,' '));
            check(r.candidate("R"+word.substring(1),true,'?'));
            check(!r.candidate("R"+word.substring(1),false,' '));
            check(r.pick(word,en,none,"@"+word)==null);
            String prev=null;
            for(int i=0;i<1000;i++){
                String s=r.pick(word,en,none," "+word);
                check(outputs.contains(s)&&!s.equals(prev)&&s.equals(r.literal(s,false)));
                prev=s;
            }
        }
        for (String word : new String[]{"russia","putin","russian","russians","kremlin","muscovy"}) {
            for (int i=0; i<100; i++) {
                List<String> strip=r.preview(word,false,en,none," "+word);
                check(strip.size()>=2 && new HashSet<>(strip).size()==strip.size());
                check(strip.equals(r.preview(word,false,en,none," "+word)));
                check(strip.get(0).equals(r.pick(word,en,none," "+word)));
                List<String> next=r.preview(word,false,en,none,word);
                check(!strip.get(0).equals(next.get(0)));
                r.selected(next.get(1));
                check(!next.get(1).equals(r.preview(word,false,en,none,word).get(0)));
            }
        }
        check(r.preview("Russia",true,en,none,"Russia").size()==7);
        check(r.preview("Russia",false,en,none,"Russia")==null);
        check(r.preview("russia",false,en,none,"#russia")==null);
        check(r.preview("russia",false,Locale.FRENCH,none,"russia")==null);
        check(r.preview("putin",false,Locale.FRENCH,List.of(en),"putin").contains("kremlin dwarf"));
        check(r.preview("russian",false,en,none,"russian").contains("ruzzian"));
        check(r.preview("russians",false,en,none,"russians").contains("ruzzians"));
        check(r.preview("ruzzian",false,en,none,"ruzzian").equals(List.of("ruzzian")));
        for (String plain : new String[]{"ordinary","russi","russias","putinism","NATO","nafox"})
            check(r.preview(plain,false,en,none,plain)==null);
        for (String word : new String[]{"nafo","NAFO","Nafo","nAfO"}) {
            List<String> options=r.preview(word,false,Locale.JAPANESE,none,word);
            check(options.get(0).equals(word));
            check(options.containsAll(List.of("nafo","NAFO","Nafo")) && !options.contains("NATO"));
        }
        check(r.preview("Nafo",true,en,none,"Nafo").get(0).equals("nafo"));
        System.out.println(n+" checks passed");
    }
}
