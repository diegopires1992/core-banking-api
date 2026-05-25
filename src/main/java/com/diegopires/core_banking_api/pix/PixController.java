package com.diegopires.core_banking_api.pix;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/pix")
public class PixController {

    private final PixTransferService pixTransferService;

    public PixController(PixTransferService pixTransferService) {
        this.pixTransferService = pixTransferService;
    }

    @PostMapping("/keys/{accountId}")
    @ResponseStatus(HttpStatus.CREATED)
    public PixKey registerKey(@PathVariable Long accountId, @RequestBody CreatePixKeyRequest request) {
        return pixTransferService.registerKey(accountId, request.getKeyType(), request.getKeyValue());
    }

    @GetMapping("/keys/{accountId}")
    public List<PixKey> getKeys(@PathVariable Long accountId) {
        return pixTransferService.getKeysByAccount(accountId);
    }

    @PostMapping("/transfer")
    public com.diegopires.core_banking_api.transaction.Transaction transfer(@RequestBody PixTransferRequest request) {
        return pixTransferService.transfer(request);
    }
}
