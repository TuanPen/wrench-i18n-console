package vip.changpeng.myi18n.domain.catalog.model.valobj;

public enum DirectionEnumVO {
    LTR, RTL;

    public String code() {
        return name().toLowerCase();
    }

    public static DirectionEnumVO fromCode(String code) {
        if (code == null || code.isBlank()) {
            return LTR;
        }
        return "rtl".equalsIgnoreCase(code.trim()) ? RTL : LTR;
    }
}
