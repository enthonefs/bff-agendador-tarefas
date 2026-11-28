package com.javanauta.bffagendadortarefas.infrastructure.client.config;

import com.javanauta.bffagendadortarefas.infrastructure.exceptions.BusinessException;
import com.javanauta.bffagendadortarefas.infrastructure.exceptions.ConflictException;
import com.javanauta.bffagendadortarefas.infrastructure.exceptions.InvalidDataException;
import com.javanauta.bffagendadortarefas.infrastructure.exceptions.ResourceNotFoundException;
import com.javanauta.bffagendadortarefas.infrastructure.exceptions.UnauthorizedException;
import feign.Response;
import feign.codec.ErrorDecoder;

public class FeignError implements ErrorDecoder {
    @Override
    public Exception decode(String s, Response response) {

        switch (response.status()){
            case 400:
                return new InvalidDataException("Os dados enviados não respeitam as regras do serviço.");
            case 409:
                return new ConflictException("Erro, atributo já existente ");
            case 403:
                return new ResourceNotFoundException("Erro, atributo não encontrado ");
            case 401:
                return new UnauthorizedException("Erro, usuário não autorizado ");
            default:
                return new BusinessException("Erro de servidor");
        }
    }
}
