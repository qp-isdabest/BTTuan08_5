package vn.iotstar.dto;

public class CategoryInput {
    private String categoryName;
    private String icon;

    public CategoryInput() {
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }
}
