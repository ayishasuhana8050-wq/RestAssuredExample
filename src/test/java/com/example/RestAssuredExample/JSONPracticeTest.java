package com.example.RestAssuredExample;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import static io.restassured.RestAssured.given;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;
import org.json.JSONObject;
import org.json.JSONArray;
import com.fasterxml.jackson.databind.ObjectMapper;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.testng.annotations.DataProvider;
import java.util.List;


public class JSONPracticeTest {

    // Reusable RequestSpecification
    RequestSpecification reqSpec = new RequestSpecBuilder()
            .setBaseUri("https://jsonplaceholder.typicode.com")
            .setContentType("application/json")
            .build();

    // Reusable ResponseSpecification
    ResponseSpecification respSpec = new ResponseSpecBuilder()
            .expectStatusCode(200)
            .expectContentType("application/json; charset=utf-8")
            .build();
    
    @BeforeMethod
    public void setup() {
        System.out.println("=== Before each test method ===");
        // You can initialize RequestSpecification or test data here
    }
    @AfterMethod
    public void tearDown() {
        System.out.println("=== After each test method ===");
        // Cleanup, logging, or reset operations
    }
    @DataProvider(name = "postData")
    public Object[][] getPostData() {
        return new Object[][] {
            {1, "DataProvider Title 1", "This is body 1"},
            {2, "DataProvider Title 2", "This is body 2"},
            {3, "DataProvider Title 3", "This is body 3"}
        };
    }
    
    @Test
	public void jsonObjectExample() {
	    JSONObject obj = new JSONObject();
	    obj.put("id", 1);
	    obj.put("title", "My First Post");
	    obj.put("body", "This is the content of the post");

	    System.out.println("JSON Object: " + obj.toString());
	}
	@Test
	public void jsonArrayExample() {
	    JSONArray arr = new JSONArray();

	    JSONObject post1 = new JSONObject();
	    post1.put("id", 1);
	    post1.put("title", "Post 1");

	    JSONObject post2 = new JSONObject();
	    post2.put("id", 2);
	    post2.put("title", "Post 2");

	    arr.put(post1);
	    arr.put(post2);

	    System.out.println("JSON Array: " + arr.toString());
	}
	@Test
	public void nestedJsonExample() {
	    JSONObject user = new JSONObject();
	    user.put("userId", 1);
	    user.put("name", "Ayisha");

	    JSONArray posts = new JSONArray();

	    JSONObject post1 = new JSONObject();
	    post1.put("id", 101);
	    post1.put("title", "Hello World");

	    JSONObject post2 = new JSONObject();
	    post2.put("id", 102);
	    post2.put("title", "Rest Assured Practice");

	    posts.put(post1);
	    posts.put(post2);

	    user.put("posts", posts);

	    System.out.println("Nested JSON: " + user.toString());
	}
	@Test
	public void extractValuesFromObject() {
	    Response response = RestAssured.given()
	            .get("https://jsonplaceholder.typicode.com/posts/1");

	    // Extract fields
	    int id = response.jsonPath().getInt("id");
	    String title = response.jsonPath().getString("title");
	    String body = response.jsonPath().getString("body");

	    System.out.println("ID: " + id);
	    System.out.println("Title: " + title);
	    System.out.println("Body: " + body);

	    // Assertions
	    Assert.assertEquals(id, 1);
	    Assert.assertNotNull(title);
	}
	@Test
	public void extractValuesFromArray() {
	    Response response = RestAssured.given()
	            .get("https://jsonplaceholder.typicode.com/comments?postId=1");

	    // Extract as list
	    List<String> emails = response.jsonPath().getList("email");
	    System.out.println("Emails: " + emails);

	    // Extract first element
	    String firstName = response.jsonPath().getString("[0].name");
	    System.out.println("First comment name: " + firstName);

	    // Assertions
	    Assert.assertTrue(emails.size() > 0);
	}
	@Test
	public void extractValuesFromNestedJson() {
	    JSONObject user = new JSONObject();
	    user.put("userId", 1);
	    user.put("name", "Ayisha");
	    JSONArray posts = new JSONArray();
	    posts.put(new JSONObject().put("id", 101).put("title", "Hello World"));
	    posts.put(new JSONObject().put("id", 102).put("title", "Rest Assured Practice"));
	    user.put("posts", posts);

	    // Extract nested values
	    int userId = user.getInt("userId");
	    String userName = user.getString("name");
	    String firstPostTitle = user.getJSONArray("posts").getJSONObject(0).getString("title");

	    System.out.println("User ID: " + userId);
	    System.out.println("User Name: " + userName);
	    System.out.println("First Post Title: " + firstPostTitle);

	    Assert.assertEquals(userId, 1);
	    Assert.assertEquals(firstPostTitle, "Hello World");
	}
	@Test
	public void serializationExample() throws Exception {
	    Post post = new Post();  
	    post.userId = 1;
	    post.title = "Hello Serialization";
	    post.body = "Jackson Test";

	    ObjectMapper mapper = new ObjectMapper();
	    String json = mapper.writeValueAsString(post);

	    System.out.println("Serialized JSON: " + json);
	}
	@Test
	public void deserializationExample() throws Exception {
	    String jsonResponse = "{\"userId\":1,\"id\":1,\"title\":\"Test Title\",\"body\":\"Test Body\"}";

	    ObjectMapper mapper = new ObjectMapper();
	    Post post = mapper.readValue(jsonResponse, Post.class);

	    System.out.println("Deserialized Post Title: " + post.title);
	}
	@Test
	public void getWithRequestAndResponseSpec() {
	    given()
	        .spec(reqSpec) // use reusable request spec
	    .when()
	        .get("/posts/1") // endpoint
	    .then()
	        .spec(respSpec) // use reusable response spec
	        .log().all(); // optional: logs the request & response
	}
	@Test
	public void postWithRequestAndResponseSpec() {
	    Post post = new Post();
	    post.userId = 1;
	    post.title = "RequestSpec Post";
	    post.body = "Testing Request & Response Spec";

	    given()
	        .spec(reqSpec)
	        .body(post)
	    .when()
	        .post("/posts")
	    .then()
	        .statusCode(201) // override response spec if needed
	        .log().all();
	}
	// Reusable GET method
	public Response sendGetRequest(String endpoint) {
	    return given()
	            .spec(reqSpec)
	        .when()
	            .get(endpoint)
	        .then()
	            .spec(respSpec)
	            .extract().response(); // extract response for further use
	}
	@Test
	public void testReusableGet() {
	    Response response = sendGetRequest("/posts/1");

	    // Print response body
	    System.out.println("Response Body: " + response.getBody().asString());

	    // Validate a field
	    String title = response.jsonPath().getString("title");
	    System.out.println("Title: " + title);
	    Assert.assertNotNull(title);
	}
	// Reusable POST method
	public Response sendPostRequest(String endpoint, Object body, int expectedStatusCode) {
	    return given()
	            .spec(reqSpec)
	            .body(body)
	        .when()
	            .post(endpoint)
	        .then()
	            .statusCode(expectedStatusCode)
	            .log().all()
	            .extract().response();
	}
	@Test
	public void testReusablePost() {
	    Post post = new Post();
	    post.userId = 1;
	    post.title = "Reusable Post";
	    post.body = "This is a reusable method test";

	    Response response = sendPostRequest("/posts", post, 201);

	    String returnedTitle = response.jsonPath().getString("title");
	    Assert.assertEquals("Reusable Post", returnedTitle);
	}
	@Test
	public void testLoggingRequestAndResponse() {
	    Post post = new Post();
	    post.userId = 1;
	    post.title = "Logging Test";
	    post.body = "Check logging in console";

	    given()
	        .spec(reqSpec)
	        .body(post)
	        .log().all() // logs request method, URI, headers, body
	    .when()
	        .post("/posts")
	    .then()
	        .log().all() // logs response status, headers, body
	        .statusCode(201);
	}
	@Test
	public void testConditionalLogging() {
	    Post post = new Post();
	    post.userId = 1;
	    post.title = "Conditional Logging";
	    post.body = "Only log if test fails";

	    given()
	        .spec(reqSpec)
	        .body(post)
	        .log().ifValidationFails() // request logging if test fails
	    .when()
	        .post("/posts")
	    .then()
	        .log().ifValidationFails() // response logging if test fails
	        .statusCode(201);
	}
	@Test
	public void basicAuthTest() {
	    given()
	        .spec(reqSpec)
	        .auth().preemptive().basic("admin", "password123")
	    .when()
	        .get("/posts/1")
	    .then()
	        .statusCode(200)
	        .log().all();
	}
	@Test
	public void tokenAuthTest() {
	    String token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9";

	    given()
	        .spec(reqSpec)
	        .header("Authorization", "Bearer " + token)
	    .when()
	        .get("/posts/1")
	    .then()
	        .statusCode(200)
	        .log().all();
	}
	@Test
	public void hamcrestStringExample() {
	    String message = "Rest Assured is awesome";
	    assertThat(message, containsString("Assured"));
	    assertThat(message, startsWith("Rest"));
	    assertThat(message, endsWith("awesome"));
	}

	@Test
	public void hamcrestListExample() {
	    List<String> fruits = List.of("Apple", "Banana", "Mango");
	    assertThat(fruits, hasSize(3));
	    assertThat(fruits, hasItem("Banana"));
	    assertThat(fruits, not(hasItem("Orange")));
	}

	@Test
	public void hamcrestApiExample() {
	    given()
	        .spec(reqSpec)
	    .when()
	        .get("/posts/1")
	    .then()
	        .statusCode(200)
	        .body("id", equalTo(1))
	        .body("userId", not(0))
	        .body("title", containsString("sunt aut facere"));
	} 
	@Test(dataProvider = "postData")
	public void dataDrivenPostTest(int userId, String title, String body) {
	    Post post = new Post();
	    post.userId = userId;
	    post.title = title;
	    post.body = body;

	    Response response = given()
	            .spec(reqSpec)
	            .body(post)
	        .when()
	            .post("/posts")
	        .then()
	            .statusCode(201)
	            .extract().response();

	    System.out.println("Created Post -> " + response.getBody().asString());
	    Assert.assertEquals(response.jsonPath().getString("title"), title);
	}
	 
	}
	

