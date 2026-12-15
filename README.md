# Förskoleportalen
Applikationen är tänkt att fungera som en plattform för föräldrar att få information om sina barns skolgång i förskolan,
och för skolpersonalen att kunna administrera och kommunicera med föräldrar.

Obs! Skolprojekt!
Detta är ett skolprojekt utvecklat i utbildningssyfte och är inte avsett att användas i skarp drift eller för verkliga verksamheter. 
Applikationen saknar fullständiga säkerhets-, integritets- och produktionsanpassningar och bör därför inte användas med riktiga personuppgifter.

### Hur du kör
- Klona Git-repot
- Öppna en Unix-terminal i projektets rot (där ``docker-compose.yml`` finns)
- Starta Docker engine 
- Kör först skriptet ``install.sh``, med kommandot ``$ bash install.sh``
- När skriptet kört färdigt, kör skriptet ``run.sh``, med kommandot ``$ bash run.sh``
- Gå till http://localhost:3000 för att testa applikationen. 
Det kan dock dröja tills alla tjänster är igång från att du kör ``run.sh``,
så om någon tjänst inte är tillgänglig, var god vänta en stund till. 

### Testkonton
Applikationen initieras med lite testdata, däribland några användarkonton. Du kan testa applikationen med följande exempelkonton:

E-post: ``nisse.hult@email.com`` | Lösenord: parent123

E-post: ``teacher.gustavsson@school.com`` | Lösenord: teacher123

E-post: ``admin@school.com`` | Lösenord: admin123
