package tests;

import base.TestBase;
import utils.JsonUtil;
import io.restassured.RestAssured;
import org.json.JSONArray;
import org.json.JSONObject;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import static io.restassured.RestAssured.given;

public class ProductAddTests extends TestBase {

    @Test
    public void dataDrivenTestUsingJson() throws Exception {
        String filePath = "src/test/resources/payloads/addProduct.json";
        String content = JsonUtil.loadJson(filePath);
        JSONArray testDataArray = new JSONArray(content);

        SoftAssert softAssert = new SoftAssert();
        System.out.println("🔍 Running Data-Driven Tests for Add Product");

        for (int i = 0; i < testDataArray.length(); i++) { // Use < not <=
            JSONObject obj = testDataArray.getJSONObject(i);
            String testCase = obj.optString("testCase", "Unknown Case");
            int expectedStatus = obj.optInt("expectedStatus", 200); // Default 200

            System.out.println("\n🧪 Running Test Case: " + testCase);

            int actualStatusCode =
                given()
                    .header("Authorization", "dN02jShBGvQMEt71zvPIJK1skwhEpSaCe5TidJANpqI")
                    .contentType("application/json")
                    .body(obj.toString())
                .when()
                    .post("/addProduct")
                .then()
                    .log().status()
                    .extract().statusCode();

            if (actualStatusCode == expectedStatus) {
                System.out.println("✅ " + testCase + " PASSED");
            } else {
                System.out.println("❌ " + testCase + " FAILED (Expected: " + expectedStatus + ", Actual: " + actualStatusCode + ")");
            }

            softAssert.assertEquals(actualStatusCode, expectedStatus, "Test Case Failed → " + testCase);
        }

        // Report all soft assertion failures at the end
        softAssert.assertAll();
    }
}
