package cn.blockforge.generated.goetysupreme.data;

/** 只列入智慧蛇龙，不按前缀猜测战争机械、投射物或战蟒。 */
public final class SerponRules {
    private SerponRules() {}
    public static int summon(String id) {
        return switch(id) {
            case "serpon_colonial_soldier", "serpon_pioneer" -> 10;
            case "serpon_flame_wizard" -> 20;
            case "serpon_intruder", "serpon_rioter" -> 30;
            case "serpon_fire_apostle" -> 50;
            case "serpon_combat_executer" -> 100;
            default -> 0;
        };
    }
    public static int focus(String id) {
        return switch(id){
            case "serpon_head_focus" -> 20;
            case "serpon_flame_focus" -> 40;
            case "serpon_crown_focus" -> 60;
            default -> 0;
        };
    }
    public static int tier(int n){return n<0?-1:Math.min(5,n/200);}
    public static boolean trade(int n,boolean commander){return n >= (commander?0:-500);}
    public static int price(int base,int n,boolean alloy){
        if(n<0)return Math.min(64,base*2);
        return alloy?Math.max(1,(base*(10-tier(n))+9)/10):base;
    }
    public static int stock(int base,int n){return base*(4+Math.min(4,Math.max(0,tier(n))))/4;}
    public static int reward(int paid){return (paid+3)/4;}
}
