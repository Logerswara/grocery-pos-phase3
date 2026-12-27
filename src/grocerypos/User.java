package grocerypos;

public abstract class User{
    private String userId;
    private String name;
    
    public User(String userId, String name){
        this.userId = userId;
        this.name = name;
    }
    
    public String getUserId(){
        return userId;
    }
    
    public void setUserId(){
        this.userId = userId;
    }
    
    public String getName(){
    return name;    
    }
    
    public void setName(){
        this.name = name;
    }
    
    public abstract String getRole();
}