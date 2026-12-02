package br.com.erp.ecommerce.modules.purchase.mapper;

import br.com.erp.ecommerce.modules.product.domain.Product;
import br.com.erp.ecommerce.modules.purchase.domain.Purchase;
import br.com.erp.ecommerce.modules.purchase.domain.PurchaseItem;
import br.com.erp.ecommerce.modules.purchase.dto.request.PurchaseItemRequest;
import br.com.erp.ecommerce.modules.purchase.dto.request.PurchaseRequest;
import br.com.erp.ecommerce.modules.purchase.dto.request.PurchaseUpdateRequest;
import br.com.erp.ecommerce.modules.purchase.dto.response.PurchaseItemResponse;
import br.com.erp.ecommerce.modules.purchase.dto.response.PurchaseResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public class PurchaseMapper {

    public Purchase toEntity(PurchaseRequest request, Map<Long, Product> productsById) {
        Objects.requireNonNull(request, "PurchaseRequest não pode ser nulo.");
        Objects.requireNonNull(productsById, "Mapa de produtos não pode ser nulo.");

        Purchase purchase = new Purchase();
        purchase.setFornecedor(request.fornecedor().trim());
        purchase.setNumeroNota(request.numeroNota().trim());
        purchase.setDataCompra(request.dataCompra());
        purchase.setValorFrete(request.valorFrete());
        purchase.setValorTotal(request.valorTotal());

        for (PurchaseItemRequest itemRequest : request.itens()) {
            Product product = productsById.get(itemRequest.produtoId());
            if (product == null) {
                throw new IllegalArgumentException("Produto não encontrado para o ID: " + itemRequest.produtoId());
            }

            PurchaseItem purchaseItem = new PurchaseItem();
            purchaseItem.setProduct(product);
            purchaseItem.setQuantidade(itemRequest.quantidade());
            purchaseItem.setCustoUnitario(itemRequest.custoUnitario());
            purchaseItem.calcularSubtotal();
            purchase.addItem(purchaseItem); // addItem já define purchaseItem.purchase
        }

        return purchase;
    }

    /** Atualiza só o cabeçalho. Itens são imutáveis (alteram estoque e custo médio). Campos nulos/em branco são ignorados. */
    public Purchase updateEntity(Purchase purchase, PurchaseUpdateRequest request) {
        Objects.requireNonNull(purchase, "Compra não pode ser nula.");
        Objects.requireNonNull(request, "PurchaseUpdateRequest não pode ser nulo.");

        if (StringUtils.hasText(request.fornecedor())) purchase.setFornecedor(request.fornecedor().trim());
        if (StringUtils.hasText(request.numeroNota())) purchase.setNumeroNota(request.numeroNota().trim());
        if (request.dataCompra() != null) purchase.setDataCompra(request.dataCompra());
        if (request.valorFrete() != null) purchase.setValorFrete(request.valorFrete());
        return purchase;
    }

    public PurchaseItemResponse fromEntity(PurchaseItem purchaseItem) {
        if (purchaseItem == null) {
            return null;
        }

        Long purchaseId = purchaseItem.getPurchase() != null ? purchaseItem.getPurchase().getId() : null;
        Long productId = purchaseItem.getProduct() != null ? purchaseItem.getProduct().getId() : null;

        return new PurchaseItemResponse(purchaseItem.getId(), purchaseId, productId, purchaseItem.getQuantidade(), purchaseItem.getCustoUnitario(), purchaseItem.getSubtotal());
    }

    public PurchaseResponse fromEntity(Purchase purchase) {
        if (purchase == null) {
            return null;
        }

        List<PurchaseItemResponse> itens = purchase.getItems() != null
                ? purchase.getItems().stream().map(this::fromEntity).toList()
                : Collections.emptyList();

        return new PurchaseResponse(purchase.getId(), purchase.getFornecedor(), purchase.getNumeroNota(), purchase.getDataCompra(), purchase.getValorFrete(), purchase.getValorTotal(), itens);
    }
}