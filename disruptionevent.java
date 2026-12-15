package model;

public class disruptionevent extends baseentity {
    private String category;
    private String targetid;
    private int extradays;

    public disruptionevent(String id, String reason, String targetid, int extradays) {
        this(id, "SUPPLY_SHOCK", reason, targetid, extradays);
    }

    public disruptionevent(String id, String category, String reason, String targetid, int extradays) {
        super(id, reason);
        this.category = category;
        this.targetid = targetid;
        this.extradays = Math.max(1, extradays);
    }

    public String getCategory() { return category; }
    public String gettargetid() { return targetid; }
    public int getextradays() { return extradays; }

    @Override
    public String getSummary() {
        return "[" + category + "] target: " + targetid + " | +" + extradays + "d (" + name + ")";
    }
}
