package com.practice.rsa.controller

import com.practice.rsa.dto.request.encryptanddecrypt.DecryptFileRequest
import com.practice.rsa.dto.response.encryptanddecrypt.DecryptFileResponse
import com.practice.rsa.service.DecryptFileService
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/rsa")
class DecryptFileController(val decryptFileService: DecryptFileService) {
    @PostMapping("/decrypt-file", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun decryptFile(
        @RequestParam("encryptedFilePath") encryptedFilePath: MultipartFile,
        @RequestParam("encryptedKey") encryptedKey: String,
        @RequestParam("initializerVector") initializerVector: String,
        @RequestParam("privateKey") privateKey: String,
        @RequestParam("originalFileName") originalFileName: String
    ): ResponseEntity<ByteArray> {
        val request = DecryptFileRequest(
            encryptedFilePath = encryptedFilePath,
            encryptedKey = encryptedKey,
            initializerVector = initializerVector,
            privateKey = privateKey
        )
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"$originalFileName\"")
            .body(decryptFileService.decryptFile(request))
    }
}