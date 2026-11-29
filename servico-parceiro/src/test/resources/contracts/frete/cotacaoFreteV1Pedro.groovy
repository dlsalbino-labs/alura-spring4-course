package contracts.frete

org.springframework.cloud.contract.spec.Contract.make {
    request {
        method 'GET'
        urlPath('/api/v1/cotacao') {
            queryParameters {
                parameter('cliente': $(consumer(regex('pedro@alura\\.com')), producer('pedro@alura.com')))
            }
        }
    }
    response {
        status 200
        body("35.00")
        headers {
            header 'Content-Type', 'application/json'
        }
    }
}
