package base;

import io.restassured.RestAssured;
import org.testng.annotations.BeforeClass;

public class BaseTest {

    @BeforeClass(alwaysRun = true)
    public void setup() {
        RestAssured.baseURI = "https://petstore.swagger.io/v2";

        RestAssured.requestSpecification = RestAssured.given()
                .accept("application/json");

        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }
}