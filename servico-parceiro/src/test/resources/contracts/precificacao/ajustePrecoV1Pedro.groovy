package contracts.precificacao

org.springframework.cloud.contract.spec.Contract.make {
    request {
        method 'GET'
        urlPath('/api/v1/ajuste') {
            queryParameters {
                parameter('cliente': $(consumer(regex('pedro@alura\\.com')), producer('pedro@alura.com')))
            }
        }
    }
    response {
        status 200
        body("1.10")
        headers {
            header 'Content-Type', 'application/json'
        }
    }
}
