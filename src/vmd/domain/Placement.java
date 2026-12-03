package vmd.domain;

// 상품 배치(착장) 1건. 조회 화면용으로 상품·스타일 정보를 함께 담는다.
// 날짜는 SQL에서 TO_CHAR로 바꿔 문자열로 받는다. (화면 표시만 하므로)
public class Placement {
    private String placementId;
    private String displayId;
    private String productId;
    private String productCode;
    private String styleName;
    private String color;
    private String productSize;
    private String fitPart;
    private String startDate;
    private String endDate;
    private String endReason;

    public String getPlacementId() {
        return placementId;
    }

    public void setPlacementId(String placementId) {
        this.placementId = placementId;
    }

    public String getDisplayId() {
        return displayId;
    }

    public void setDisplayId(String displayId) {
        this.displayId = displayId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public String getStyleName() {
        return styleName;
    }

    public void setStyleName(String styleName) {
        this.styleName = styleName;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getProductSize() {
        return productSize;
    }

    public void setProductSize(String productSize) {
        this.productSize = productSize;
    }

    public String getFitPart() {
        return fitPart;
    }

    public void setFitPart(String fitPart) {
        this.fitPart = fitPart;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getEndReason() {
        return endReason;
    }

    public void setEndReason(String endReason) {
        this.endReason = endReason;
    }
}
