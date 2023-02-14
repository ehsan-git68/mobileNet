package ir.gict.payeshapp.dataModels;


public class DbDataModel {
    int id;
    String testDate , comments;
    Integer routId;
    Integer storeStatus;

    public DbDataModel(int id, String testDate,Integer routId, Integer storeStatus , String comments) {
        this.id = id;
        this.testDate = testDate;
        this.routId = routId;
        this.storeStatus = storeStatus;
        this.comments = comments;
    }

    public void setId(int newID) {
        this.id = newID;
    }

    public void setTestDate(String testDate) {
        this.testDate = testDate;
    }

    public void setRoutId(Integer routId) {
        this.storeStatus = routId;
    }

    public void setStoreStatus(Integer storeStatus) {
        this.storeStatus = storeStatus;
    }
    public void setComments(String comments) {
        this.comments = comments;
    }


    public int getId() {
        return id;
    }

    public String getTestDate() {
        return testDate;
    }

    public Integer getRoutId() {
        return routId;
    }
    public Integer getStoreStatus() {
        return storeStatus;
    }
    public String getComments() {
        return comments;
    }


}
