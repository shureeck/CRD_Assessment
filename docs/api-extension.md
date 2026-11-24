# Connecting a Real Application or API

> **TEMPLATE ONLY.** The assessment provides no endpoint, schema, authentication or environment. Nothing in this file
> runs, and none of it has been tested. It documents the intended extension point.

## What stays unchanged

Tests depend only on `RebalancingClient` (package `org.example.clients`):

```java
RebalanceResponse rebalance(RebalanceRequest request);   // throws RebalancingRejectedException when the system rejects input
```

The interface extends `AutoCloseable`; `close()` has an empty default and is where a real adapter releases HTTP clients or browser sessions. `BaseRebalancingTest` obtains a new client for every test from a prototype-scoped Spring bean and closes it afterwards.

## Steps once a contract exists

1. **Get the contract** - OpenAPI/Swagger or example requests/responses, status codes, auth, base URL (Q-15).
2. **Add dependencies** to `pom.xml` (test scope): `io.rest-assured:rest-assured` and, for JSON mapping, `com.fasterxml.jackson.core:jackson-databind` (check first whether the Spring Boot parent already manages and provides it). Pin current versions.
3. **Write the adapter** in `src/main/java/org/example/adapters/`:

```java
// TEMPLATE - requires the real contract; field names, path and status codes below are placeholders.
public final class RestRebalancingClient implements RebalancingClient {
    private final RequestSpecification spec;

    public RestRebalancingClient(String baseUrl) {
        this.spec = new RequestSpecBuilder().setBaseUri(baseUrl).setContentType(ContentType.JSON).build();
    }

    @Override
    public RebalanceResponse rebalance(RebalanceRequest request) {
        Response response = RestAssured.given().spec(spec).body(toRequestJson(request))   // map to the real schema
                .post("<REAL_PATH>");
        if (response.statusCode() == 400) {                                               // real error contract
            throw new RebalancingRejectedException(toField(response), response.asString());
        }
        response.then().statusCode(200);
        return toResponse(response);                                                       // map from the real schema
    }
}
```

Note: `RebalancingRejectedException` currently takes a `RebalanceRequestFields` enum value (`TOTAL_ASSET`, `SECURITIES`, `SECURITY`, `CURRENT_PERCENT`, `UNIT_PRICE`, `TARGET_PERCENT`) and a message, and exposes the field name through `field()`. `toField(response)` above stands for mapping the real error body to one of those values. If the real API names fields differently, extend the enum or add a constructor that accepts a plain field name.

4. **Register it** as a bean in `org.example.config.RebalancingConfiguration`:

```java
@Bean
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@ConditionalOnProperty(name = "rebalancing.client", havingValue = "rest")
RebalancingClient restClient(@Value("${rebalancing.baseUrl}") String baseUrl) {
    return new RestRebalancingClient(baseUrl);
}
```

Then run with `-Drebalancing.client=rest -Drebalancing.baseUrl=...` (or set both in `application.properties`). The existing `reference` bean is selected when `rebalancing.client` is `reference` or missing.
5. **Parse money as BigDecimal** (e.g. `JsonPath` with `JsonConfig.numberReturnType(BIG_DECIMAL)` or Jackson `USE_BIG_DECIMAL_FOR_FLOATS`). Default JSON parsing yields `double`, which would reintroduce the problem this suite avoids.
6. **Re-baseline the `assumption` group** against the real error contract; add API-only checks (status codes, schema, content type, malformed JSON, wrong types - which cover TC-015).
7. **For a browser-only product**, implement the same interface with a UI driver instead; keep UI tests few.

## What would NOT be claimed

Until step 1 is done, no statement should be made that these tests verify the employer's application.