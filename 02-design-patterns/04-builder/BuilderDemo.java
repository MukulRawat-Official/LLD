import java.util.HashMap;
import java.util.Map;

enum HttpMethod{
    GET,POST,PUT,DELETE
};



class HttpRequest{
    private final HttpMethod method;
    private final String url;
    private final Map<String,String> query;
    private final Map<String,String> headers;
    private final String body;
    private final int timeout;
    private final boolean redirect;


    private HttpRequest(Builder b)
    {
        // will get builder object which will intiall all;
        this.method = b.method;
        this.url = b.url;
        this.query = Map.copyOf(b.queries);
        this.headers = Map.copyOf(b.headers);
        this.body = b.body;
        this.timeout = b.timeout;
        this.redirect = b.redirect;
    
    }

    // getters 

    public String getHttpMethod(){
        return this.method.toString();
    }

    public String getUrl(){
        return this.url;
    }

    // Other getters (getQuery, getHeaders, getBody, getTimeout, isRedirect) can be added similarly.


    public static class Builder{
        private final HttpMethod method;
        private final String url;
        private Map<String,String> queries = new HashMap<>();
        private Map<String,String> headers = new HashMap<>();
        private String body;
        private int timeout;
        private boolean redirect;


        public Builder(HttpMethod method, String url){
            if(method == null){
                throw new IllegalArgumentException("HTTP method cannot be null");
            }
            if(url == null || url.isBlank() || (!url.startsWith("https://") && !url.startsWith("http://"))){
                throw new IllegalArgumentException("URL must start with http:// or https://");
            }
            this.method = method;
            this.url = url;
            this.body = null;
            this.timeout = 5000;
            this.redirect = true;
        }

        public HttpRequest build(){
            // must have final cases
            if((method == HttpMethod.GET || method == HttpMethod.DELETE) && body != null && !body.isBlank()){
                throw new IllegalArgumentException(method + " request cannot have a non-empty body");
            }
            return new HttpRequest(this);
        }

        Builder addBody(String body){
            this.body = body;
            return this;
        }
        Builder addTimeout(int timeout){
          if(timeout <= 0){
            throw new IllegalArgumentException("Timeout cannot be or zero or Negative");
          }
          this.timeout = timeout;
          return this;
        }

        Builder addRedirect(boolean redirects){
            this.redirect = redirects;
            return this;
        }

        public Builder addQueryParam(String query ,String value){
            if(query == null || query.isBlank() || value == null){
                throw new IllegalArgumentException("Either query or parameter are null");
            }
            this.queries.put(query, value);
            return this;
        }

        public Builder addQueryParams(Map<String,String>queryParams){
            if(queryParams == null){
                throw new IllegalArgumentException("Query Param cannot be null");
            }
            for(Map.Entry<String,String> query: queryParams.entrySet()){
                addQueryParam(query.getKey() , query.getValue());
            }
            return this;
        }

        public Builder addHeader(String query ,String value){
            if(query == null || query.isBlank() ||  value == null){
                throw new IllegalArgumentException("Either query or parameter are null");
            }
            this.headers.put(query, value);
            return this;
        }

        public Builder addHeaders(Map<String,String> headers){
            if(headers == null){
                throw new IllegalArgumentException("Headers cannot be null");
            }
            for(Map.Entry<String,String> header: headers.entrySet()){
                addHeader(header.getKey() , header.getValue());
            }
            return this;
        }
    }   
}

public class BuilderDemo{
    public static void  main(String args[]){
        Map<String, String> headers = new HashMap<>(Map.of("Auth", "Bearer 123"));
        HttpRequest request;

        try
        {
        
        request = new HttpRequest.Builder(HttpMethod.GET, "Https://Amazon.in")
        .addQueryParams(Map.of("page", "1", "limit", "20"))
        .addHeaders(headers)
        .addBody("I love you")
        .build();

        }
        catch(Exception e){
            System.out.println(e.getMessage());     
        }
        

        try {
        
        request = new HttpRequest.Builder(HttpMethod.GET, "https://Amazon.in")
        .addQueryParams(Map.of("page", "1", "limit", "20"))
        .addHeaders(headers)
        .addBody("I love you")
        .build();

        System.out.printf("Case 2: URL = %s , Method = %s ", request.getHttpMethod() , request.getUrl());
        }
        catch(Exception e){
            System.out.println(e.getMessage());  
        }


        try {
        
        request = new HttpRequest.Builder(HttpMethod.PUT, "https://shouldpass.in")
        .addQueryParams(Map.of("page", "1", "limit", "20"))
        .addHeaders(headers)
        .addBody("I love you")
        .build();

        System.out.printf("Case 3: URL = %s , Method = %s%n", request.getUrl(), request.getHttpMethod());
        }
        catch(Exception e){
            System.out.println(e.getMessage());  
        }
        
        
    }
}