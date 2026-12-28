package br.com.capi.tempo;

import java.util.*;
public final class UsageTrackerTest {
    public static void main(String[] args){
        Budget b=new Budget();b.enabled=true;b.earning.add("a");b.earning.add("c");b.selected.add("b");
        UsageTracker t=new UsageTracker();
        t.reset(1000);t.consume(100,1,"a","X");
        assert t.current().isEmpty();
        t.consume(1100,1,"a","X");
        t.consume(1300,1,"a","Y");
        t.consume(1400,23,"a","X");
        assert t.current().equals("a");
        t.consume(2000,1,"b","Z");t.consume(2010,2,"a","Y");
        assert t.current().equals("b");
        t.consume(2400,2,"b","Z");
        t.consume(2700,1,"c","B");
        UsageTracker.post(b,t.finish(2800),0,0);
        assert b.used()==400&&b.learned()==1000:"split";
        t.consume(2700,1,"c","B");
        t.consume(2900,15,"android",null);
        t.consume(3000,1,"a","X");
        assert t.current().isEmpty();
        t.consume(3500,16,"android",null);
        t.consume(3600,17,"android",null);
        t.consume(3700,1,"a","X");
        assert t.current().isEmpty();
        t.consume(3900,18,"android",null);
        t.consume(4100,1,"a","X");t.consume(4200,23,"a","X");
        UsageTracker.post(b,t.finish(5000),0,0);
        assert b.learned()==1200:"lock";
        t.consume(5100,1,"a","X");t.consume(5350,2,"a","X");
        UsageTracker.post(b,t.finish(5450),5200,5150);
        assert b.learned()==1350:"midnight";
        t.consume(5500,1,"b","Y");UsageTracker.post(b,t.finish(6000),0,5900);
        assert b.used()==500:"configuration cutoff";
        t.reset(10000);t.consume(7300,1,"a",null);
        assert t.finish(11000).isEmpty();
        assert !UsageTracker.safeGap(65000,65000)&&!UsageTracker.safeGap(4000,1000)&&UsageTracker.safeGap(1000,1040);
        System.out.println("Transições rápidas, tela apagada, bloqueio, duplicação, meia-noite e pausas OK");
    }
}
