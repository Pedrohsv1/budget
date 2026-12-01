package com.pedro.budget.controller;

import com.pedro.budget.dto.PersonSummaryResponse;
import com.pedro.budget.dto.TransactionResponse;
import com.pedro.budget.entity.Transaction.Transaction;
import com.pedro.budget.service.TransactionService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pedro.budget.dto.PersonRequest;
import com.pedro.budget.dto.PersonResponse;
import com.pedro.budget.dto.validation.OnCreate;
import com.pedro.budget.dto.validation.OnUpdate;
import com.pedro.budget.entity.User;
import com.pedro.budget.service.PersonService;

import lombok.AllArgsConstructor;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/persons")
@AllArgsConstructor
public class PersonController {
    private final PersonService personService;
    private final TransactionService transactionService;

    @PostMapping()
    public ResponseEntity<PersonResponse> createPerson(@Validated(OnCreate.class) @RequestBody PersonRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(personService.createPerson(request, user));
    }

    @GetMapping()
    public ResponseEntity<Page<PersonResponse>> listPersons(@AuthenticationPrincipal User user,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        PageRequest pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(personService.listPersons(user, pageable));
    }

    // GET /persons/summary?month=&year=

    @GetMapping("/summary")
    public ResponseEntity<Page<PersonSummaryResponse>> listSummaryPerson(@AuthenticationPrincipal User user,
                                                                         @RequestParam(required = false) Integer month,
                                                                         @RequestParam(required = false) Integer year,
                                                                         @PageableDefault(page = 0, size = 20, sort = { "name" }, direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(personService.listSummaryPerson(user, month, year, pageable));
    }

    // GET /person/{personId}/transactions

    @GetMapping("/{personId}/transaction")
    public ResponseEntity<Page<TransactionResponse>> listTransactionsPerson(@AuthenticationPrincipal User user,
                                                                            @PathVariable UUID personId,
                                                                            @RequestParam(required = false) Integer month,
                                                                            @RequestParam(required = false) Integer year,
                                                                            @PageableDefault(page = 0, size = 20, sort = {"date"}, direction = Sort.Direction.ASC) Pageable pageable) {

        Sort fixedIdSort = pageable.getSort().and(Sort.by(Sort.Direction.ASC, "id"));

        Pageable pageableSorted = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                fixedIdSort
        );

        return ResponseEntity.ok(transactionService.listTransactionsPerson(user, personId, month, year, pageableSorted));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PersonResponse> updatePerson(@PathVariable UUID id,
            @Validated(OnUpdate.class) @RequestBody PersonRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.OK).body(personService.updatePerson(id, request, user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePerson(@PathVariable UUID id, @AuthenticationPrincipal User user) {
        personService.deletePerson(id, user);
        return ResponseEntity.noContent().build();
    }
}
