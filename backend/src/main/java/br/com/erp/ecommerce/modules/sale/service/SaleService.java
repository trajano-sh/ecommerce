package br.com.erp.ecommerce.modules.sale.service;

import br.com.erp.ecommerce.core.exception.BusinessException;
import br.com.erp.ecommerce.core.exception.NotFoundException;
import br.com.erp.ecommerce.core.util.PageResponse;
import br.com.erp.ecommerce.modules.sale.domain.Sale;
import br.com.erp.ecommerce.modules.sale.dto.request.SaleRequest;
import br.com.erp.ecommerce.modules.sale.dto.request.SaleUpdateRequest;
import br.com.erp.ecommerce.modules.sale.dto.response.SaleResponse;
import br.com.erp.ecommerce.modules.sale.mapper.SaleMapper;
import br.com.erp.ecommerce.modules.sale.repository.SaleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SaleService {

    private final SaleRepository saleRepository;
    private final SaleMapper mapper;

    @Transactional
    public SaleResponse create(SaleRequest request) {
        validateExternalCode(request.codigoPedidoExterno(), null);
        Sale sale = mapper.toEntity(request);
        return mapper.fromEntity(saleRepository.save(sale));
    }

    @Transactional
    public SaleResponse update(Long saleId, SaleUpdateRequest request) {
        Sale sale = findBySaleId(saleId);
        validateExternalCode(request.codigoPedidoExterno(), sale.getCodigoPedidoExterno());
        mapper.updateEntity(sale, request);
        return mapper.fromEntity(sale);
    }

    public PageResponse<SaleResponse> listAll(Pageable pageable) {
        return PageResponse.from(saleRepository.findAll(pageable).map(mapper::fromEntity));
    }

    public SaleResponse findById(Long saleId) {
        return mapper.fromEntity(findBySaleId(saleId));
    }

    @Transactional
    public void delete(Long saleId) {
        saleRepository.delete(findBySaleId(saleId));
    }

    private void validateExternalCode(String newCode, String currentCode) {
        if (newCode == null || newCode.isBlank()) return;

        String code = newCode.trim();
        if (!code.equals(currentCode) && saleRepository.existsByCodigoPedidoExterno(code))
            throw new BusinessException("Já existe uma venda com esse código de pedido externo.", HttpStatus.CONFLICT);
    }

    private Sale findBySaleId(Long saleId) {
        return saleRepository.findById(saleId)
                .orElseThrow(() -> new NotFoundException("Venda não encontrada."));
    }
}