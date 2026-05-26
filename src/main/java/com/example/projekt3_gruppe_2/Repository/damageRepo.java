package com.example.projekt3_gruppe_2.Repository;

import com.example.projekt3_gruppe_2.Model.Damage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

@Repository
public class damageRepo {
    @Autowired
    DataSource dataSource;

    public void saveDamage(Damage damage){

        String sql = "INSERT INTO damage(damageDescription, price, damageReport_id) VALUES (?,?,?)";

        try(Connection connection = dataSource.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)){

            statement.setString(1, damage.getDescription());
            statement.setInt(2, damage.getPrice());
            statement.setObject(3, damage.getDamageReportId());

            statement.executeUpdate();

        }catch(SQLException e){
            e.printStackTrace();
        }
    }

    public ArrayList<Damage> getAllDamages(){

        ArrayList<Damage> damageList = new ArrayList<>();

        String sql = "SELECT * FROM damage";

        try(Connection connection = dataSource.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery()){

            while(resultSet.next()){

                Damage damage = new Damage();

                damage.setId(resultSet.getInt("id"));
                damage.setDescription(resultSet.getString("damageDescription"));
                damage.setPrice(resultSet.getInt("price"));
                damage.setDamageReportId(resultSet.getObject("damageReport_id", Integer.class));

                damageList.add(damage);
            }

        }catch(SQLException e){
            e.printStackTrace();
        }

        return damageList;
    }

    public ArrayList<Damage> getDamagesByReportId(int reportId){
        ArrayList<Damage> damageList = new ArrayList<>();
        String sql="SELECT * FROM damage WHERE damageReport_id=?";

        try(Connection connection=dataSource.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setInt(1, reportId);

            try(ResultSet resultSet=statement.executeQuery()){
                while(resultSet.next()){
                    Damage damage = new Damage(resultSet.getInt("id"),
                            resultSet.getString("damageDescription"),
                            resultSet.getInt("price"),
                            resultSet.getObject("damageReport_id", Integer.class));
                    damageList.add(damage);
                }
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return damageList;
    }


    public void updateDamage(Damage damage){
        String sql="SELECT damage SET damageDescription=?, price=?, WHERE id=?";

        try(Connection connection=dataSource.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setString(1,damage.getDescription());
            statement.setInt(2, damage.getPrice());
            statement.setInt(3, damage.getId());
            statement.executeUpdate();

        }catch (SQLException e){
            e.printStackTrace();
        }
    }

    public void deleteDamagesByReportId(int reportId){
        String sql="DELETE FROM damage WHERE damageReport_id=?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, reportId);
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

}
