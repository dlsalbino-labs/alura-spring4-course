package contracts.precificacao

org.springframework.cloud.contract.spec.Contract.make {
    request {
        method 'GET'
        urlPath('/api/v1/ajuste') {
            queryParameters {
                parameter('cliente': $(consumer(regex('joao@alura\\.com')), producer('joao@alura.com')))
            }
        }
    }
    response {
        status 200
        body("0.95")
        headers {
            header 'Content-Type', 'application/json'
        }
    }
}
