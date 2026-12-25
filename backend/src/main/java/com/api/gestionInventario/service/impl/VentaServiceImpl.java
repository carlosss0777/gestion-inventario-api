package com.api.gestionInventario.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import com.api.gestionInventario.dto.request.DetalleVentaRequestDTO;
import com.api.gestionInventario.dto.request.VentaRequestDTO;
import com.api.gestionInventario.dto.response.VentaResponseDTO;
import com.api.gestionInventario.dto.response.VentaResumenDTO;
import com.api.gestionInventario.exception.InsufficientStockException;
import com.api.gestionInventario.exception.ResourceAlreadyExistsException;
import com.api.gestionInventario.exception.ResourceNotFoundException;
import com.api.gestionInventario.mapper.DetalleVentaMapper;
import com.api.gestionInventario.mapper.VentaMapper;
import com.api.gestionInventario.model.DetalleVenta;
import com.api.gestionInventario.model.MovimientoInventario;
import com.api.gestionInventario.model.Producto;
import com.api.gestionInventario.model.Usuario;
import com.api.gestionInventario.model.Venta;
import com.api.gestionInventario.model.Enums.EstadoVenta;
import com.api.gestionInventario.model.Enums.TipoMovimiento;
import com.api.gestionInventario.model.Enums.TipoOrigen;
import com.api.gestionInventario.repository.MovimientoInventarioRepository;
import com.api.gestionInventario.repository.ProductoRepository;
import com.api.gestionInventario.repository.VentaRepository;
import com.api.gestionInventario.service.VentaService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VentaServiceImpl implements VentaService {
    private final VentaMapper mapper;
    private final VentaRepository repository;
    private final ProductoRepository productoRepository;
    private final DetalleVentaMapper dvMapper;
    private final MovimientoInventarioRepository mInvRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<VentaResumenDTO> get(EstadoVenta estado, Pageable pageable) {
        
        return repository.buscar(estado, pageable)
                .map(mapper::toVentaResumenDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public VentaResponseDTO getById(Integer id) {
        
        Venta venta = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venta no encontrada con id: " + id));

        return mapper.toVentaDetalladaDTO(venta);
    }

    @Override
    @Transactional
    public VentaResponseDTO create(VentaRequestDTO dto) {
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        Usuario user = (Usuario) authentication.getPrincipal();

        List<MovimientoInventario> movimientos = new ArrayList<>();

        BigDecimal total = BigDecimal.ZERO;

        Venta venta = Venta.builder()
                .usuario(user)
                .nombreCliente(dto.getNombreCliente())
                .total(BigDecimal.ZERO)
                .fechaHora(LocalDateTime.now())
                .build();

        for(DetalleVentaRequestDTO dv: dto.getDetalles()){
            
            Producto p = productoRepository.findActivoByIdForUpdate(dv.getIdProducto())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + dv.getIdProducto()));
            
            if(p.getStock() < dv.getCantidad()) throw new InsufficientStockException("No hay suficiente stock para realizar la transaccion");

            Integer nuevoStock = p.getStock() - dv.getCantidad();

            p.setStock(nuevoStock);
            
            DetalleVenta detalle = dvMapper.toEntity(dv, venta, p);
            venta.getDetalles().add(detalle);

            total = total.add(p.getPrecio().multiply(BigDecimal.valueOf(dv.getCantidad())));

            MovimientoInventario movimientoInventario = MovimientoInventario.builder()
                    .producto(p)
                    .usuario(user)
                    .venta(venta)
                    .tipoMovimiento(TipoMovimiento.SALIDA)
                    .fechaHora(venta.getFechaHora())
                    .cantidad(dv.getCantidad())
                    .tipoOrigen(TipoOrigen.VENTA)
                    .motivo(dto.getMotivo())
                    .build();

            movimientos.add(movimientoInventario);
        }

        venta.setTotal(total);
        Venta saved = repository.save(venta);

        for (MovimientoInventario movimiento : movimientos) {
            movimiento.setVenta(saved);
        }

        mInvRepository.saveAll(movimientos);
        return mapper.toVentaDetalladaDTO(saved);

    }

    @Override
    @Transactional
    public void anularVenta(Integer id) {
        Venta venta = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venta no encontrada con id: " + id));

        if(venta.getEstado().equals(EstadoVenta.ANULADA)){
            throw new ResourceAlreadyExistsException("La venta ya ha sido anulada");
        }

        venta.setEstado(EstadoVenta.ANULADA);

        repository.save(venta);

    }

    

}
