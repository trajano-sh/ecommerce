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
        purchase.setFornecedor(request.fornecedor());
        purchase.setNumeroNota(request.numeroNota());
        purchase.setDataCompra(request.dataCompra());
        purchase.setValorFrete(request.valorFrete());
        purchase.setValorTotal(request.valorTotal());

        List<PurchaseItemRequest> itens = request.itens() != null ? request.itens() : List.of();
        for (PurchaseItemRequest itemRequest : itens) {
            Product product = productsById.get(itemRequest.produtoId());
            if (product == null) {
                throw new IllegalArgumentException("Produto não encontrado para o ID: " + itemRequest.produtoId());
            }

            PurchaseItem purchaseItem = new PurchaseItem();
            purchaseItem.setPurchase(purchase);
            purchaseItem.setProduct(product);
            purchaseItem.setQuantidade(itemRequest.quantidade());
            purchaseItem.setCustoUnitario(itemRequest.custoUnitario());
            purchaseItem.calcularSubtotal();
            purchase.addItem(purchaseItem);
        }

        return purchase;
    }

    public Purchase updateEntity(Purchase purchase, PurchaseUpdateRequest request, Map<Long, Product> productsById) {

        Objects.requireNonNull(request, "PurchaseRequest não pode ser nulo.");
        Objects.requireNonNull(productsById, "Mapa de produtos não pode ser nulo.");
        if (request.fornecedor() != null) purchase.setFornecedor(request.fornecedor());
        if (request.numeroNota() != null) purchase.setNumeroNota(request.numeroNota());
        if (request.dataCompra() != null) purchase.setDataCompra(request.dataCompra());
        if (request.valorFrete() != null) purchase.setValorFrete(request.valorFrete());
        if (request.valorTotal() != null) purchase.setValorTotal(request.valorTotal());
        List<PurchaseItemRequest> itens = request.itens() != null ? request.itens() : List.of();
        for (PurchaseItemRequest itemRequest : itens) {
            Product product = productsById.get(itemRequest.produtoId());
            if (product == null) {
                throw new IllegalArgumentException("Produto não encontrado para o ID: " + itemRequest.produtoId());
            }

            PurchaseItem purchaseItem = new PurchaseItem();
            purchaseItem.setPurchase(purchase);
            purchaseItem.setProduct(product);
            purchaseItem.setQuantidade(itemRequest.quantidade());
            purchaseItem.setCustoUnitario(itemRequest.custoUnitario());
            purchaseItem.calcularSubtotal();
            purchase.addItem(purchaseItem);
        }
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

        List<PurchaseItemResponse> itens = purchase.getItems() != null ? purchase.getItems().stream().map(this::fromEntity).toList() : Collections.emptyList();

        return new PurchaseResponse(purchase.getId(), purchase.getFornecedor(), purchase.getNumeroNota(), purchase.getDataCompra(), purchase.getValorFrete(), purchase.getValorTotal(), itens);
    }
}

