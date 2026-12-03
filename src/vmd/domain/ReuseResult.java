package vmd.domain;

// 재착장 확인 결과 (Q-04)
// skuUsed: 같은 SKU(색상·사이즈까지 같은 상품)를 이 마네킹에 입힌 적이 있는가
// styleUsed: 같은 스타일(색상·사이즈가 달라도)을 이 마네킹에 입힌 적이 있는가
public class ReuseResult {
    private final boolean skuUsed;
    private final boolean styleUsed;

    public ReuseResult(boolean skuUsed, boolean styleUsed) {
        this.skuUsed = skuUsed;
        this.styleUsed = styleUsed;
    }

    public boolean isSkuUsed() {
        return skuUsed;
    }

    public boolean isStyleUsed() {
        return styleUsed;
    }
}
