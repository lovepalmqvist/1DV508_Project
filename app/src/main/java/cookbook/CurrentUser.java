package cookbook;

/**
 * Class for the current user of the application.
 */
public class CurrentUser {

  private int userId;
  private String userName;
  private String name;

  /**
   * Constructor for CurrentUser.
   */
  public CurrentUser(int userId, String userName, String name) {
    setUserId(userId);
    setName(name);
    setUserName(userName);
  }
  
  private void setName(String name) {
    this.name = name;
  }

  private void setUserId(int userId) {
    this.userId = userId;
  }

  private void setUserName(String userName) {
    this.userName = userName;
  }

  public String getName() {
    return this.name;
  }

  public String getUserName() {
    return this.userName;
  }

  public int getUserId() {
    return this.userId;
  }

}
