<#import "utils.ftl" as u>

  <@u.page>
    <form action="/ligne" method="POST">
      <p>
        <label for="noligne">Numéro de ligne</label>
        <input type="number" name="noligne" id="noligne" />
      </p>
      <p>
        <label for="nom">Nom</label>
        <input type="text" name="nom" id="nom" />
      </p>
      <p>
        <input type="submit" value="Ajouter"/>
      </p>
      </form>
  </@u.page>
