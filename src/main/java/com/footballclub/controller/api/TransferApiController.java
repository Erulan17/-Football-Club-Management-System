package com.footballclub.controller.api;

import com.footballclub.dto.TransferForm;
import com.footballclub.dto.TransferResponse;
import com.footballclub.entity.Transfer;
import com.footballclub.mapper.TransferMapper;
import com.footballclub.service.TransferService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/transfers")
public class TransferApiController {

    private final TransferService transferService;

    public TransferApiController(TransferService transferService) {
        this.transferService = transferService;
    }

    @GetMapping
    public List<TransferResponse> list() {
        return transferService.findAll().stream().map(TransferMapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public TransferResponse get(@PathVariable Long id) {
        return TransferMapper.toResponse(transferService.findById(id));
    }

    /** Executes a transfer. 422 when the budget is too small or the transfer is invalid. */
    @PostMapping
    public ResponseEntity<TransferResponse> execute(@Valid @RequestBody TransferForm form) {
        Transfer transfer = transferService.executeTransfer(form);
        return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(transfer.getId()).toUri()).body(TransferMapper.toResponse(transfer));
    }
}
