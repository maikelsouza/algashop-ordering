package com.algaworks.algashop.ordering.infrastructure.adapters.in.web.shoppingcart;

import com.algaworks.algashop.ordering.core.domain.model.customer.CustomerNotFoundException;
import com.algaworks.algashop.ordering.core.domain.model.product.ProductNotFoundException;
import com.algaworks.algashop.ordering.core.ports.in.shoppingcart.*;
import com.algaworks.algashop.ordering.infrastructure.config.security.SecurityAnnotations.CanReadShoppingCarts;
import com.algaworks.algashop.ordering.infrastructure.config.security.SecurityAnnotations.CanWriteShoppingCarts;
import com.algaworks.algashop.ordering.presentation.UnprocessableEntityException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(path = "/api/v1/shopping-carts")
@RequiredArgsConstructor
public class ShoppingCartController {

    private final ForManagingShoppingCarts forManagingShoppingCarts;

    private final ForQueringShoppingCarts forQueringShoppingCarts;


    @CanWriteShoppingCarts
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ShoppingCartOutput create(@RequestBody @Valid ShoppingCartInput input) {
        UUID shoppingCartId;
        try{
            shoppingCartId = forManagingShoppingCarts.createNew(input.getCustomerId());
        }catch (CustomerNotFoundException e){
            throw new UnprocessableEntityException(e.getMessage(), e);
        }

        return forQueringShoppingCarts.findById(shoppingCartId);
    }

    @CanReadShoppingCarts
    @GetMapping("/{shoppingCartId}")
    public ShoppingCartOutput findById(@PathVariable UUID shoppingCartId){
        return forQueringShoppingCarts.findById(shoppingCartId);
    }

    @CanReadShoppingCarts
    @GetMapping("/{shoppingCartId}/items")
    public ShoppingCartItemListModel findItems(@PathVariable UUID shoppingCartId){
        List<ShoppingCartItemOutput> items = forQueringShoppingCarts.findById(shoppingCartId).getItems();
        return new ShoppingCartItemListModel(items);
    }

    @CanWriteShoppingCarts
    @DeleteMapping("/{shoppingCartId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID shoppingCartId){
        forManagingShoppingCarts.delete(shoppingCartId);
    }

    @CanWriteShoppingCarts
    @DeleteMapping("/{shoppingCartId}/items")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void empty(@PathVariable UUID shoppingCartId){
        forManagingShoppingCarts.empty(shoppingCartId);
    }

    @CanWriteShoppingCarts
    @PostMapping("/{shoppingCartId}/items")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addItem(@PathVariable UUID shoppingCartId, @RequestBody @Valid ShoppingCartItemInput input){
        input.setShoppingCartId(shoppingCartId);
        try{
            forManagingShoppingCarts.addItem(input);
        } catch (ProductNotFoundException e){
            throw new UnprocessableEntityException(e.getMessage(), e);
        }

    }

    @CanWriteShoppingCarts
    @DeleteMapping("/{shoppingCartId}/items/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeItem(@PathVariable UUID shoppingCartId, @PathVariable UUID itemId){
        forManagingShoppingCarts.removeItem(shoppingCartId, itemId);
    }

}
