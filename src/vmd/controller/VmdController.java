package vmd.controller;

import vmd.domain.ComboItem;
import vmd.domain.Product;
import vmd.domain.ReuseResult;
import vmd.repository.LookupRepository;
import vmd.repository.PlacementRepository;
import vmd.repository.ProductRepository;
import vmd.view.FittingHistoryPan;
import vmd.view.ProductPan;
import vmd.view.ReplacePan;
import vmd.view.center.SetFrame;

import javax.swing.*;
import java.util.ArrayList;

// 화면(view)과 DB 처리(repository)를 연결한다.
// 버튼을 누르면: 입력 확인 → repository 호출 → 결과를 화면에 다시 표시
public class VmdController extends JFrame {

    private final ProductRepository productRepository = new ProductRepository();
    private final PlacementRepository placementRepository = new PlacementRepository();
    private final LookupRepository lookupRepository = new LookupRepository();

    private final ProductPan productPan = new ProductPan();
    private final FittingHistoryPan historyPan = new FittingHistoryPan();
    private final ReplacePan replacePan = new ReplacePan();

    public VmdController() {

        // ---------- 탭 1. 상품 관리 ----------
        productPan.setStyleList(lookupRepository.selectStyles());
        refreshProducts();

        productPan.getBtnSearch().addActionListener(e -> {
            productPan.setProductList(productRepository.select(
                    productPan.getSearchWord(), productPan.getSearchIndex()));
        });

        productPan.getBtnShowAll().addActionListener(e -> {
            productPan.clearSearchWord();
            productPan.setProductList(productRepository.select("", 0));
        });

        productPan.getBtnInsert().addActionListener(e -> insertProduct());
        productPan.getBtnUpdate().addActionListener(e -> updateProduct());
        productPan.getBtnDelete().addActionListener(e -> deleteProduct());

        // ---------- 탭 2. 마네킹 착장 조회 ----------
        historyPan.getComboStore().addActionListener(e ->
                loadMannequins(historyPan.getComboStore(), historyPan.getComboMannequin()));

        historyPan.getComboMannequin().addActionListener(e -> refreshHistory());

        historyPan.getBtnCheck().addActionListener(e -> checkReuse());

        // ---------- 탭 3. 상품 교체 ----------
        replacePan.getComboStore().addActionListener(e ->
                loadMannequins(replacePan.getComboStore(), replacePan.getComboMannequin()));

        replacePan.getComboMannequin().addActionListener(e -> refreshReplace());

        replacePan.getBtnReplace().addActionListener(e -> replaceProduct());

        // 매장 목록을 넣으면 위에서 연결한 이벤트가 이어서 마네킹 → 착장 목록을 불러온다.
        ArrayList<ComboItem> stores = lookupRepository.selectStores();
        for (ComboItem store : stores) {
            historyPan.getComboStore().addItem(store);
            replacePan.getComboStore().addItem(store);
        }

        // 탭 화면 구성
        JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.add("상품 관리", productPan);
        tabbedPane.add("마네킹 착장 조회", historyPan);
        tabbedPane.add("상품 교체", replacePan);
        add(tabbedPane);

        // 프레임 설정
        SetFrame.setFrame(this, "VMD 마네킹 착장 관리 프로그램", 1000, 720);
    }

    // ================= 탭 1. 상품 관리 =================

    private void insertProduct() {
        Product product = productPan.getProduct();
        if (!isFilled(product)) return;

        try {
            if (productRepository.existsId(product.getProductId())) {
                showMessage("이미 있는 상품ID입니다: " + product.getProductId());
                return;
            }
            if (isDuplicate(product)) return;

            productRepository.insert(product);
            refreshProducts();
            productPan.clearForm();
            showMessage("상품이 등록되었습니다.");
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void updateProduct() {
        if (!productPan.isSelectedMode()) {
            showMessage("수정할 상품을 목록에서 먼저 선택하세요.");
            return;
        }

        Product product = productPan.getProduct();
        if (!isFilled(product)) return;

        try {
            if (isDuplicate(product)) return;

            int updated = productRepository.update(product);
            if (updated > 0) {
                refreshProducts();
                productPan.clearForm();
                showMessage("상품 정보가 수정되었습니다.");
            } else {
                showMessage("수정할 상품을 찾지 못했습니다.");
            }
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void deleteProduct() {
        if (!productPan.isSelectedMode()) {
            showMessage("삭제할 상품을 목록에서 먼저 선택하세요.");
            return;
        }

        String productId = productPan.getProduct().getProductId();

        try {
            // 착장 이력이 있는 상품은 지우지 않는다. 지우면 과거 착장 기록이 사라지기 때문이다.
            // (DB에서도 fk_placement_product 외래키가 삭제를 막는다.)
            int used = productRepository.countPlacements(productId);
            if (used > 0) {
                showMessage(productId + " 상품은 착장 이력이 " + used + "건 있어 삭제할 수 없습니다.\n"
                        + "착장 이력은 보존해야 하므로, 판매 중단 상품도 기록으로 남겨 둡니다.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    productId + " 상품을 삭제할까요?", "상품 삭제 확인", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            int deleted = productRepository.delete(productId);
            if (deleted > 0) {
                refreshProducts();
                productPan.clearForm();
                showMessage("상품이 삭제되었습니다.");
            } else {
                showMessage("삭제할 상품을 찾지 못했습니다.");
            }
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    // 상품코드 중복과 스타일·색상·사이즈 조합 중복을 따로 확인하고, 걸린 조건과 겹치는 상품을 알려 준다.
    private boolean isDuplicate(Product product) {
        String sameCode = productRepository.findSameCode(product);
        if (sameCode != null) {
            showMessage("상품코드 '" + product.getProductCode() + "'는 " + sameCode
                    + " 상품이 이미 쓰고 있습니다.\n상품코드를 다른 값으로 바꾸세요.");
            return true;
        }

        String sameSku = productRepository.findSameSku(product);
        if (sameSku != null) {
            showMessage("스타일·색상·사이즈 조합(" + product.getStyleCode() + " / " + product.getColor()
                    + " / " + product.getProductSize() + ")이 " + sameSku + " 상품과 같습니다.\n"
                    + "같은 SKU는 한 번만 등록할 수 있습니다.");
            return true;
        }
        return false;
    }

    // 필수 입력값 확인
    private boolean isFilled(Product product) {
        if (product.getProductId().isEmpty() || product.getProductCode().isEmpty()
                || product.getStyleCode().isEmpty() || product.getColor().isEmpty()
                || product.getProductSize().isEmpty()) {
            showMessage("상품ID, 상품코드, 스타일, 색상, 사이즈를 모두 입력하세요.");
            return false;
        }
        return true;
    }

    // 상품이 바뀌면 상품 목록과 다른 탭의 상품 콤보박스도 함께 갱신한다.
    private void refreshProducts() {
        productPan.setProductList(productRepository.select("", 0));

        ArrayList<ComboItem> products = lookupRepository.selectProducts();
        historyPan.setCandidateList(products);
        replacePan.setProductList(products);
    }

    // ================= 탭 2, 3 공통 =================

    // 매장을 고르면 그 매장의 마네킹 목록을 채운다.
    private void loadMannequins(JComboBox<ComboItem> comboStore, JComboBox<ComboItem> comboMannequin) {
        ComboItem store = (ComboItem) comboStore.getSelectedItem();
        comboMannequin.removeAllItems();
        if (store == null) return;

        for (ComboItem mannequin : lookupRepository.selectMannequins(store.getId())) {
            comboMannequin.addItem(mannequin);
        }
    }

    // ================= 탭 2. 마네킹 착장 조회 =================

    private void refreshHistory() {
        ComboItem mannequin = (ComboItem) historyPan.getComboMannequin().getSelectedItem();
        if (mannequin == null) {
            historyPan.setCurrentList(new ArrayList<>());
            historyPan.setHistoryList(new ArrayList<>());
            return;
        }

        historyPan.setCurrentList(placementRepository.selectCurrent(mannequin.getId()));
        historyPan.setHistoryList(placementRepository.selectHistory(mannequin.getId()));
        historyPan.setResultText("후보 상품을 고르고 재착장 확인을 누르세요.");
    }

    private void checkReuse() {
        ComboItem mannequin = (ComboItem) historyPan.getComboMannequin().getSelectedItem();
        ComboItem product = (ComboItem) historyPan.getComboCandidate().getSelectedItem();
        if (mannequin == null || product == null) {
            showMessage("마네킹과 후보 상품을 선택하세요.");
            return;
        }

        try {
            ReuseResult result = placementRepository.checkReuse(mannequin.getId(), product.getId());
            historyPan.setResultText(product.getId()
                    + "  →  같은 SKU: " + (result.isSkuUsed() ? "Y" : "N")
                    + "  /  같은 스타일: " + (result.isStyleUsed() ? "Y" : "N"));
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    // ================= 탭 3. 상품 교체 =================

    private void refreshReplace() {
        ComboItem mannequin = (ComboItem) replacePan.getComboMannequin().getSelectedItem();
        if (mannequin == null) {
            replacePan.setCurrentList(new ArrayList<>());
            return;
        }
        replacePan.setCurrentList(placementRepository.selectCurrent(mannequin.getId()));
    }

    private void replaceProduct() {
        String oldPlacementId = replacePan.getSelectedPlacementId();
        ComboItem mannequin = (ComboItem) replacePan.getComboMannequin().getSelectedItem();
        ComboItem newProduct = replacePan.getNewProduct();

        if (oldPlacementId.isEmpty() || mannequin == null) {
            showMessage("교체할 배치를 목록에서 먼저 선택하세요.");
            return;
        }
        if (newProduct == null) {
            showMessage("새 상품을 선택하세요.");
            return;
        }
        if (newProduct.getId().equals(replacePan.getSelectedProductId())) {
            showMessage("지금 착장 중인 상품과 같은 상품입니다. 다른 상품을 고르세요.");
            return;
        }

        try {
            // 이 프로젝트의 핵심: 교체 전에 같은 마네킹 재착장 여부를 알려 준다.
            ReuseResult reuse = placementRepository.checkReuse(mannequin.getId(), newProduct.getId());
            String reuseText;
            if (reuse.isSkuUsed()) {
                reuseText = "주의: 이 마네킹에 같은 SKU를 입힌 적이 있습니다.";
            } else if (reuse.isStyleUsed()) {
                reuseText = "참고: 이 마네킹에 같은 스타일(다른 색상·사이즈)을 입힌 적이 있습니다.";
            } else {
                reuseText = "이 마네킹에 처음 입히는 스타일입니다.";
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    oldPlacementId + " 배치를 종료하고 " + newProduct.getName() + "(으)로 교체할까요?\n\n"
                            + reuseText,
                    "상품 교체 확인", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            String taskDesc = replacePan.getTaskDesc();
            if (taskDesc.isEmpty()) {
                taskDesc = oldPlacementId + " 상품을 " + newProduct.getId() + "(으)로 교체";
            }

            String[] ids = placementRepository.replace(oldPlacementId, newProduct.getId(),
                    replacePan.getFitPart(), replacePan.getEndReason(), taskDesc);

            refreshReplace();
            refreshHistory();
            showMessage("교체가 완료되었습니다.\n"
                    + "작업 " + ids[0] + " 추가, " + oldPlacementId + " 종료, 새 배치 " + ids[1] + " 추가");
        } catch (RuntimeException ex) {
            // 교체 중 오류가 나면 repository에서 이미 rollback했으므로 DB는 교체 전 상태 그대로다.
            showError(ex);
            refreshReplace();
        }
    }

    // ================= 메시지 =================

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    // 예외 메시지와 원인(DB 오류 메시지)을 함께 보여 준다.
    private void showError(RuntimeException ex) {
        String detail = ex.getCause() == null ? "" : "\n\n" + ex.getCause().getMessage();
        JOptionPane.showMessageDialog(this, ex.getMessage() + detail,
                "오류", JOptionPane.ERROR_MESSAGE);
    }
}
