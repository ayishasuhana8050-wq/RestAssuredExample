package com.example.RestAssuredExample;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.Test;
import org.junit.Assert;
import org.json.JSONObject;


public class FirstAPITest {

    @Test
    public void simpleGetTest() {
       
        String baseUrl = "https://jsonplaceholder.typicode.com/posts/1";

        // Send GET request
        Response response = RestAssured.get(baseUrl);

        // Print response body
        System.out.println("Response Body: " + response.getBody().asString());

        // Validate status code
        Assert.assertEquals(200, response.getStatusCode());
    }
    @Test
    public void simpleGetTest1() {
       
        String baseUrl = "https://jsonplaceholder.typicode.com/posts/1";

        // Send GET request
        Response response = RestAssured.get(baseUrl);

        // Print response body
        System.out.println("GET Response: " + response.getBody().asString());

        // Validate status code
        Assert.assertEquals(200, response.getStatusCode());

        // Validate a field in JSON
        String title = response.jsonPath().getString("title");
        System.out.println("Title: " + title);
        Assert.assertNotNull(title);
    }
    @Test
    public void validatedGetTest() {
        System.out.println("========== START GET TEST ==========");
        
        String baseUrl = "https://jsonplaceholder.typicode.com/posts/1";
        Response response = RestAssured.get(baseUrl);

        // Validate status code
        int statusCode = response.getStatusCode();
        System.out.println("Status Code: " + statusCode);
        Assert.assertEquals(200, statusCode);

        // Validate headers
        String contentType = response.getHeader("Content-Type");
        System.out.println("Content-Type: " + contentType);
        Assert.assertTrue(contentType.contains("application/json"));

        // Validate body
        String body = response.getBody().asString();
        System.out.println("Body: " + body);
        String title = response.jsonPath().getString("title");
        Assert.assertNotNull(title);
        Assert.assertTrue(title.length() > 0);

        System.out.println("=========== END GET TEST ===========\n");
    }

    @Test
    public void validatedPostTest() {
        System.out.println("========= START POST TEST =========");

        String baseUrl = "https://jsonplaceholder.typicode.com/posts";

        JSONObject requestBody = new JSONObject();
        requestBody.put("title", "Validated Post");
        requestBody.put("body", "This post is for validation test");
        requestBody.put("userId", 1);

        Response response = RestAssured.given()
                .header("Content-type", "application/json")
                .body(requestBody.toString())
                .when()
                .post(baseUrl)
                .then()
                .extract().response();

        // Validate status code
        int statusCode = response.getStatusCode();
        System.out.println("Status Code: " + statusCode);
        Assert.assertEquals(201, statusCode);

        // Validate headers
        String contentType = response.getHeader("Content-Type");
        System.out.println("Content-Type: " + contentType);
        Assert.assertTrue(contentType.contains("application/json"));

        // Validate body
        String body = response.getBody().asString();
        System.out.println("Body: " + body);
        String title = response.jsonPath().getString("title");
        Assert.assertEquals("Validated Post", title);

        System.out.println("========== END POST TEST ==========\n");
    }
    @Test
    public void getWithPathParam() {
        System.out.println("========= START PATH PARAM TEST =========");

        Response response = RestAssured.given()
                .pathParam("postId", 1)   // set path parameter
                .when()
                .get("https://jsonplaceholder.typicode.com/posts/{postId}");

        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("Body: " + response.getBody().asString());

        Assert.assertEquals(200, response.getStatusCode());

        System.out.println("========== END PATH PARAM TEST ==========\n");
    }

    @Test
    public void getWithQueryParam() {
        System.out.println("========= START QUERY PARAM TEST =========");

        Response response = RestAssured.given()
                .queryParam("postId", 1)   // set query parameter
                .when()
                .get("https://jsonplaceholder.typicode.com/comments");

        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("Body: " + response.getBody().asString());

        Assert.assertEquals(200, response.getStatusCode());

        System.out.println("========== END QUERY PARAM TEST ==========\n");
    }

    @Test
    public void getWithHeaders() {
        System.out.println("========= START HEADER TEST =========");

        Response response = RestAssured.given()
                .header("Accept", "application/json")   // set header
                .when()
                .get("https://jsonplaceholder.typicode.com/posts/1");

        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("Content-Type: " + response.getHeader("Content-Type"));
        System.out.println("Body: " + response.getBody().asString());

        Assert.assertEquals(200, response.getStatusCode());

        System.out.println("========== END HEADER TEST ==========\n");
    }
}