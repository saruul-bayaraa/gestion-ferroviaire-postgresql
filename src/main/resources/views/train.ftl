<#import "utils.ftl" as u>

  <@u.page>
    <table>
      <tr>
        <th>Type</th>
        <th>Numéro</th>
        <th></th>
        <th></th>

      </tr>
       <#list trains as train>
         <tr>
           <td>${train.getType()}</td>
           <td>${train.getNoTrain()}</td>
           <td>
             <a href="/depart?notrain=${train.getNoTrain()?c}">Départs</a>
           </td>
           <td>
             <form action="/train/supprimer?notrain=${train.getNoTrain()?c}" method="POST">
               <input type="submit" value="supprimer"/>
             </form>
           </td>
         </tr>
       </#list>
    </table>

    <p>
        <a href="/train/ajout">Ajouter</a>
    </p>    
  </@u.page>
