package org.fellas.nafokeys;

public class Test {
    static int checks;
    static void check(String actual, String expected) {
        if (!expected.equals(actual)) throw new AssertionError(actual + " != " + expected);
        checks++;
    }
    static void type(String input, boolean auto, String expected) {
        Casing rule = new Casing();
        String committed = "";
        for (int i=0; i<input.length(); i++) {
            String result = rule.key(input.charAt(i), auto && i==0);
            if (!rule.active()) committed += result;
        }
        check(committed + rule.finish(false), expected);
    }
    public static void main(String[] args) {
        type("russia",true,"russia");
        type("russia ",true,"russia ");
        type("russia!",true,"russia!");
        type("russia's",true,"russia's");
        type("russian",true,"Russian");
        type("russia2",true,"Russia2");
        type("run",true,"Run");
        type("read",true,"Read");
        type("r.",true,"R.");
        type("hello",true,"Hello");
        type("Russia",false,"Russia");
        type("RUSSIA",false,"RUSSIA");
        type("russia",false,"russia");
        type("reader",false,"reader");
        Casing rule = new Casing();
        for (char c : "russia".toCharArray()) rule.key(c,true);
        check(rule.back(),"russi");
        check(rule.key('a',false),"russia");
        check(rule.finish(false),"russia");
        rule.key('r',true);
        check(rule.back(),"");
        rule.key('r',true);
        rule.reset();
        check(rule.key('u',false),"u");
        System.out.println(checks + " checks passed");
    }
}
