package com.audible.config;

import com.audible.dto.AudiobookDto;
import com.audible.dto.CartDto;
import com.audible.entity.Audiobook;
import com.audible.entity.Cart;
import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();

        mapper.typeMap(Audiobook.class, AudiobookDto.class)
                .addMappings(m -> m.map(
                        source -> source.getAuthor() != null ? source.getAuthor().getName() : null,
                        AudiobookDto::setAuthor))
                .addMappings(m -> m.map(Audiobook::getAverageRating, AudiobookDto::setRating));

        mapper.typeMap(Cart.class, CartDto.class)
                .addMappings(m -> m.map(Cart::getId, CartDto::setCartId));

        return mapper;
    }
}
