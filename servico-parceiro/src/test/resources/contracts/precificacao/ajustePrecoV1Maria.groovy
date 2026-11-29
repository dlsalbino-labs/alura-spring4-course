package contracts.precificacao

org.springframework.cloud.contract.spec.Contract.make {
    request {
        method 'GET'
        urlPath('/api/v1/ajuste') {
            queryParameters {
                parameter('cliente': $(consumer(regex('maria@alura\\.com')), producer('maria@alura.com')))
            }
        }
    }
    response {
        status 200
        body("0.90")
        headers {
            header 'Content-Type', 'application/json'
        }
    }
}
