package br.com.erp.ecommerce.modules.expense.domain.enums;

public enum CategoryEnum {
    EMBALAGEM("Embalagem"), MARKENTING_ADS("Markenting e Ads"), IMPOSTOS("Impostos"), OPERACIONAL("Operacional"), OUTROS("Outros");

    private final String description;

    CategoryEnum(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
