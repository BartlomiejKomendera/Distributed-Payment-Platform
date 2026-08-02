package com.bartlomiejkomendera.transfer;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/transfers")
@RequiredArgsConstructor
public class TransferController {

    private final TransferService transferService;

    @GetMapping("/{id}")
    public TransferResponse getTransfer(@PathVariable UUID id) {
        return transferService.getTransfer(id);
    }

    @PostMapping
    public UUID createTransfer(@RequestBody CreateTransferRequest request) {
        return transferService.createTransfer(request);
    }
}