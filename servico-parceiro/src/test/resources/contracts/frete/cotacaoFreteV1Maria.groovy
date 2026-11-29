package contracts.frete

org.springframework.cloud.contract.spec.Contract.make {
    request {
        method 'GET'
        urlPath('/api/v1/cotacao') {
            queryParameters {
                parameter('cliente': $(consumer(regex('maria@alura\\.com')), producer('maria@alura.com')))
            }
        }
    }
    response {
        status 200
        body("15.00")
        headers {
            header 'Content-Type', 'application/json'
        }
    }
}
