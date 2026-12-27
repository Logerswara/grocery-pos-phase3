package grocerypos;

public class StoreManager extends User{
    
    public StoreManager(String userId, String name){
        
        super(userId, name);
    }
    
    @Override
    public String getRole(){
        return "Store Manager";
    }
}
