package playlistmanager;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.DOMImplementation;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.w3c.dom.Text;
import org.xml.sax.SAXException;

public class Playlist { //main class

    static Scanner scIn = new Scanner(System.in); //scanner for input
    
    static ArrayList<ArrayList<Object>> alDataSong = new ArrayList<>(); //list that contains all songs
    static ArrayList<Integer> alIdList = new ArrayList<>(); //list that contains all ids
    
    static DocumentBuilderFactory dbfFactory; //factory for XML document
    static DocumentBuilder dbBuilder; //builder for XML document
    static DOMImplementation diImplementation;  //implementation for XML document
    static Document dDocument; //XML document
    
    static DocumentBuilderFactory dbfShortFactory; //factory for short XML document
    static DocumentBuilder dbShortBuilder; //builder for short XML document
    static DOMImplementation diShortImplementation; //implementation for short XML document
    static Document dShortDocument;//short XML document
 
    
    
    public static void main(String[] args) { //main method
        createXML(); //create the XML document
        int iOption = -1;
     
        do{
            try{
                showMenu();//method that shows the menu
                iOption = scIn.nextInt(); //get option
                scIn.nextLine(); //clear buffer to skip to next line
                manageOption(iOption); //method that manages the selected option
            }catch(InputMismatchException ex){ //catch exception if input isn't a number
                System.out.println("There is an error: enter a number");
                scIn.nextLine(); 
            }
            
        }while(iOption != 0); //loop until exit option is selected
        
        
    }
    
    public static void showMenu(){ //method that shows the menu
        System.out.print("""
                         ************************************************************************
                            d8888b. db       .d8b.  db    db db      d888888b .d8888. d888888b
                            88  `8D 88      d8' `8b `8b  d8' 88        `88'   88'  YP `~~88~~'
                            88oodD' 88      88ooo88  `8bd8'  88         88    `8bo.      88
                            88~~~   88      88~~~88    88    88         88      `Y8b.    88
                            88      88booo. 88   88    88    88booo.   .88.   db   8D    88
                            88      Y88888P YP   YP    YP    Y88888P Y888888P `8888Y'    YP
                         
                            .88b  d88.  .d8b.  d8b   db  .d8b.   d888b  d88888b d8888b.
                            88'YbdP`88 d8' `8b 888o  88 d8' `8b 88' Y8b 88'     88  `8D
                            88  88  88 88ooo88 88V8o 88 88ooo88 88      88ooooo 88oobY'
                            88  88  88 88~~~88 88 V8o88 88~~~88 88  ooo 88~~~~~ 88`8b
                            88  88  88 88   88 88  V888 88   88 88. ~8~ 88.     88 `88.
                            YP  YP  YP YP   YP VP   V8P YP   YP  Y888P  Y88888P 88   YD
                         
                            .88b  d88. d88888b d8b   db db    db
                            88'YbdP`88 88'     888o  88 88    88
                            88  88  88 88ooooo 88V8o 88 88    88
                            88  88  88 88~~~~~ 88 V8o88 88    88
                            88  88  88 88.     88  V888 88b  d88
                            YP  YP  YP Y88888P VP   V8P ~Y8888P'
                         ************************************************************************
                         ========================================================================
                         0. Exit
                         1. Add songs
                         2. List all songs
                         3. Search by genre
                         4. Remove a song by ID
                         5. Modify song genre by ID
                         6. Show playlist statistics
                         7. Generate HTML with all songs
                         8. Generate HTML with short songs
                         ========================================================================
                         Select an option
                         >"""); //Text block for menu
    }
    
    public static void manageOption(int iOption){//method that manages the selected option
        switch(iOption){
            case 0 -> exit(); //exit option
            case 1 -> addSong(); //add song option
            case 2 -> listAllSongs(); //list all songs option
            case 3 -> searchByGenre(); //search by genre option
            case 4 -> removeSongId(); //remove song by ID option
            case 5 -> modifyGenreId(); //modify song genre by ID option
            case 6 -> showStatistics(); //show playlist statistics option
            case 7 -> generateAllSongsHTML(); //generate HTML with all songs option
            case 8 -> generateShortSongsHTML(); //generate HTML with short songs option
            default -> System.out.println("There is an error: that option is invalid "); //invalid option
        }
    }
    public static void createXML(){ //method that creates the XML document
        
        try{
            dbfFactory = DocumentBuilderFactory.newInstance(); //create factory
            dbBuilder = dbfFactory.newDocumentBuilder(); //create builder
            diImplementation = dbBuilder.getDOMImplementation(); //create implementation

            dDocument = diImplementation.createDocument(null, "playlist", null); //create document with root element "playlist"
            dDocument.setXmlVersion("1.0");//set XML version
            
            Transformer t = TransformerFactory.newInstance().newTransformer(); //create transformer
            t.transform(new DOMSource(dDocument), new StreamResult(new File("files/playlist.xml"))); //transform document to XML file
           
        }catch(ParserConfigurationException | TransformerException ex){ //catch exceptions
            System.out.println("There is an error: error to create the xml document");
        }
        
    }
    public static void exit(){ //method that exits the program
        System.out.println("Leaving...");
    }
    public static void addSong(){ //method that adds a song
        ArrayList<ArrayList<Object>>alNewSongsList = optainData(); //get song data from user
        addSongsInList(alNewSongsList); //add song to list
        createXML(); //create XML document to clear previous data
        saveAllSongs(); //save all songs to XML document
        System.out.println("Song saved without any error"); 
    }
    public static ArrayList<ArrayList<Object>> optainData(){ //method that gets song data from user
        int iId = -1;
        String strTitle;
        String strArtist;
        String strAlbum;
        String strGenre;
        String strDuration = "";
        ArrayList<Object> alAuxiliaryList = new ArrayList<>();
        ArrayList<ArrayList<Object>> alSongsList = new ArrayList<>();
        boolean bFlag = true;
        
        while(true){ //loop to get multiple songs
            
            do{
                try{
                    System.out.print("Enter the song ID (Press 0 to exit): "); 
                    iId = scIn.nextInt(); //get song ID
                    scIn.nextLine();
                    if(iId < 0){ //check if ID is valid
                        System.out.println("There is an error: the id must be great or equals to 0");
                    }else if(alIdList.contains(iId)){
                        System.out.println("There is an error: this id already exists");
                    }
                    
                }catch(InputMismatchException ex){
                    System.out.println("There is an error: enter a number");
                    scIn.nextLine();
                }
                
            }while(iId < 0 || alIdList.contains(iId)); //loop until valid id is entered
            
            
            if(iId == 0){ //If user enters 0, exit loop, else continue getting song data
                break;
            }else{
                alIdList.add(iId);
            }
            
            do{
                System.out.print("Enter the title of the song: ");
                strTitle = scIn.nextLine();
                if(strTitle.isBlank()){
                    System.out.println("There is an error: this value can't be null");
                }
            }while(strTitle.isBlank()); //loop until valid title is entered
            
            do{
                System.out.print("Enter the artist of the song: ");
                strArtist = scIn.nextLine();
                if(strArtist.isBlank()){
                    System.out.println("There is an error: this value can't be null");
                }
            }while(strArtist.isBlank()); //loop until valid artist is entered
            
            do{
                System.out.print("Enter the album of the song: ");
                strAlbum = scIn.nextLine();
                if(strAlbum.isBlank()){
                    System.out.println("There is an error: this value can't be null");
                }
            }while(strAlbum.isBlank()); //loop until valid album is entered
            
            do{
                System.out.print("Enter the genre of the song: ");
                strGenre = scIn.nextLine();
                if(strGenre.isBlank()){
                    System.out.println("There is an error: this value can't be null");
                }
            }while(strGenre.isBlank()); //loop until valid genre is entered
            
            do{
                try{
                    bFlag = true;
                    
                    System.out.print("Enter the duration of the song (mm:ss): ");
                    strDuration = scIn.nextLine();
                    String[] lisParts = strDuration.split(":");

                    int iMinutes = Integer.parseInt(lisParts[0]);
                    int iSeconds = Integer.parseInt(lisParts[1]);

                    if((iMinutes >= 0 && iMinutes <= 59) && (iSeconds >= 0 && iSeconds <= 59) && lisParts.length == 2){
                        bFlag = false;
                    }else{
                        System.out.println("There is an error: incorrect format");
                    }
                    strDuration = timeConverter(calculateDurationInSeconds(strDuration), 1);
                }catch(ArrayIndexOutOfBoundsException | NumberFormatException ex){
                    System.out.println("There is an error: incorrect format");
                }
                
                
            }while(bFlag);//loop until valid duration is entered
            
            //add song data to auxiliary list
            alAuxiliaryList.add(iId);
            alAuxiliaryList.add(strTitle);
            alAuxiliaryList.add(strArtist);
            alAuxiliaryList.add(strAlbum);
            alAuxiliaryList.add(strGenre);
            alAuxiliaryList.add(strDuration);
            
            alSongsList.add(new ArrayList<>(alAuxiliaryList)); //add auxiliary list to songs list
            alAuxiliaryList.clear(); // and clear auxiliary list for next song
        }
        return alSongsList; //return songs list
    }
    public static void addSongsInList(ArrayList<ArrayList<Object>> alNewSongsList){   //method that adds songs to the songs list
        
        for (ArrayList<Object>alList : alNewSongsList) { //loop through new songs list
            if(!alDataSong.contains(alList)){ //check if song already exists in songs list
                alDataSong.add(alList);
            }   
        }
    }
    public static void saveAllSongs(){ //method that saves all songs to XML document
        if(alDataSong.isEmpty()){ //check if songs list is empty and return if it is
            return;
        }
        
        try{ //try to save songs to XML document
            for(ArrayList<Object> alList: alDataSong){ //loop through songs list
                
                Element eSong = dDocument.createElement("song"); //create song element
                eSong.setAttribute("genre", alList.get(4).toString()); //set genre attribute
                dDocument.getDocumentElement().appendChild(eSong); //append song element to root element
                
                Element eId = dDocument.createElement("id"); //create id element
                Text tId = dDocument.createTextNode(alList.get(0).toString()); //create text node for id
                eId.appendChild(tId); //append text node to id element
                eSong.appendChild(eId); //append id element to song element
                
                //create and append title, artist, album, and duration elements 
                Element eTitle = dDocument.createElement("title");
                Text tTitle = dDocument.createTextNode(alList.get(1).toString());
                eTitle.appendChild(tTitle);
                eSong.appendChild(eTitle);
                
                Element eArtist = dDocument.createElement("artist");
                Text tArtist = dDocument.createTextNode(alList.get(2).toString());
                eArtist.appendChild(tArtist);
                eSong.appendChild(eArtist);
                
                Element eAlbum = dDocument.createElement("album");
                Text tAlbum = dDocument.createTextNode(alList.get(3).toString());
                eAlbum.appendChild(tAlbum);
                eSong.appendChild(eAlbum);
                
                Element eDuration = dDocument.createElement("duration");
                Text tDuration = dDocument.createTextNode(alList.get(5).toString());
                eDuration.appendChild(tDuration);
                eSong.appendChild(eDuration);
                
                
            }
            Transformer t = TransformerFactory.newInstance().newTransformer(); //create transformer
            t.transform(new DOMSource(dDocument), new StreamResult(new File("files/playlist.xml"))); //and transform document to XML file
            
        }catch(NullPointerException | TransformerException ex){ //catch exceptions
            System.out.println("There is an error");
        }
        
    }
    
    public static void listAllSongs(){   //method that lists all songs
        if(alDataSong.isEmpty()){ //check if songs list is empty and return
            System.out.println("There isn't any song"); 
            return;
        }
        try { //try to read XML document
            DocumentBuilderFactory dbfFactory = DocumentBuilderFactory.newInstance(); //create factory
            DocumentBuilder dbBuilder = dbfFactory.newDocumentBuilder(); //create builder
            Document dDocument; //create document
                                    
            dDocument = dbBuilder.parse(new File("files/playlist.xml")); //parse XML file
            
            NodeList listSong = dDocument.getElementsByTagName("song"); //get list of song elements
          
            for(int i = 0; i < listSong.getLength(); i++){ //loop through song elements
                Node nodo = listSong.item(i); //get song element
                
                
                if(nodo.getNodeType() == Node.ELEMENT_NODE){ //check if node is an element
                    Element e = (Element)nodo; //cast node to element
                    
                    String genre = e.getAttribute("genre"); //get genre attribute
                    System.out.println("Genre: " + genre); //print genre
                    
                    NodeList hijos = e.getChildNodes(); //get child nodes of song element
                    for(int j = 0; j< hijos.getLength(); j++){ //loop through child nodes
                        Node hijo = hijos.item(j);  //get child node
                        if(hijo.getNodeType() == Node.ELEMENT_NODE){ //check if child node is an element
                            System.out.println(hijo.getNodeName()+": "+hijo.getTextContent()); //print child node name and text content
                        }
                    }
                  System.out.println("");

                }
            }


        } catch (ParserConfigurationException | IOException | SAXException ex) { //catch exceptions
            System.out.println("There is an error");
        }
        
    }
    public static void searchByGenre(){ //method that searches songs by genre
        String strGenre = enterGenre(); //get genre from user
        getSongsByGenre(strGenre); //get songs by genre
    }
    public static String enterGenre(){ //method that gets genre from user
        String strGenre="";
        do{
            System.out.print("Enter genre:");
            strGenre = scIn.nextLine();
        }while(strGenre.isBlank()); //loop until valid genre is entered
        return strGenre; //and return genre
    }
    public static void getSongsByGenre(String strGenre){  //method that gets songs by genre
        int iCount = 0;
        try {
            DocumentBuilderFactory dbfFactory = DocumentBuilderFactory.newInstance(); //create factory
            DocumentBuilder dbBuilder = dbfFactory.newDocumentBuilder(); //create builder
            Document dDocument; //create document

            dDocument = dbBuilder.parse(new File("files/playlist.xml")); //parse XML file

            NodeList listSong = dDocument.getElementsByTagName("song"); //get list of song elements

            for(int i = 0; i < listSong.getLength(); i++){ //loop through song elements
                Node nodo = listSong.item(i); //get song element
                
                if(nodo.getNodeType() == Node.ELEMENT_NODE){ //check if node is an element
                    
                    Element e = (Element)nodo; //cast node to element
                    String genre = e.getAttribute("genre"); //get genre attribute
                    if(genre.equalsIgnoreCase(strGenre)){ //check if genre matches user input
                        System.out.println("Genre: " + genre); //print genre
                        iCount++; //increment count

                        NodeList hijos = e.getChildNodes(); //get child nodes of song element
                        for(int j = 0; j< hijos.getLength(); j++){ //loop through child nodes
                            Node hijo = hijos.item(j); //get child node
                            if(hijo.getNodeType() == Node.ELEMENT_NODE){ //check if child node is an element
                                System.out.println(hijo.getNodeName()+": "+hijo.getTextContent()); //print child node name and text content
                            }
                        }
                    }
                        
                  System.out.println("");

                }
            }
            if(iCount == 0){ //if no songs found, print message
                System.out.println("There isn't any song with this genre: "+strGenre);
            }
        } catch (ParserConfigurationException | IOException | SAXException ex) { //catch exceptions
            System.out.println("There is an error");
        }
        
    }
    
    public static void removeSongId(){ //method that removes song by ID
        int iIdRemove = enterId(); //get ID from user
        removeSongInList(iIdRemove); //remove song from list
        createXML(); // create XML document to clear previous data
        saveAllSongs(); //save all songs to XML document
        
       
    }
    
    public static int enterId(){ //method that gets ID from user
        int iId = -1;
        do{
            try{
                System.out.print("Enter the song id: "); //get ID
                iId = scIn.nextInt();
                scIn.nextLine();
                
            }catch(Exception ex){
                System.out.println("There is an error");
                scIn.nextLine();
            }
            
        }while(iId <= 0); //loop until valid ID is entered
        return iId; //and return ID
    }
    
    public static void removeSongInList(int iId){ //method that removes song from list
        
        if(!alIdList.contains(iId)){ //check if ID exists in list and return
            System.out.println("There isn't any song with this id: "+iId);
            return;
        }
        
        for(int i = 0; i < alDataSong.size(); i++){ //loop through songs list
            ArrayList<Object> alList = alDataSong.get(i); //get song data
            int iIdSong = Integer.parseInt(alList.get(0).toString()); //get song ID
            if(iId == iIdSong){  //check if ID matches user input
                alDataSong.remove(i); //remove song from list
                alIdList.remove(Integer.valueOf(iId)); //remove ID from ID list
                System.out.println("Song deleted without any error"); 
                return; //and return
            }
        }
        
    
    }
    
    public static void modifyGenreId(){ //method that modifies song genre by ID
        int iIdModify = enterId(); //get ID from user
        modifySongInList(iIdModify); //modify song in list
        createXML(); //create XML document to clear previous data
        saveAllSongs(); //save all songs to XML document
        
    }
    
    public static void modifySongInList(int iId){ //method that modifies song in list
        if(!alIdList.contains(iId)){ //check if ID exists in list and return
            System.out.println("There isn't any song with this id: "+iId);
            return; //and return
        }
        String strNewGenre = enterNewGenre(); //get new genre from user
        for(int i = 0; i < alDataSong.size(); i++){ //loop through songs list
            ArrayList<Object> alSong = alDataSong.get(i);  //get song data
            int iIdSong = Integer.parseInt(alSong.get(0).toString()); //get song ID
            
            if(iId == iIdSong){ //check if ID matches user input
                alDataSong.get(i).set(4, strNewGenre); //set new genre
                System.out.println("Genre changed without any error"); 
                return; //and return
            }
        }
        
    }
    public static String enterNewGenre(){ //method that gets new genre from user
        String strGenre = "";
        do{
            System.out.print("Enter the genre: ");
            strGenre = scIn.nextLine();
            
            if(strGenre.isBlank()){
                System.out.println("There is an error");
            }
        }while(strGenre.isBlank()); //loop until valid genre is entered
        return strGenre;
    }
    
    public static void showStatistics(){ //method that shows playlist statistics
        showTotalNumberSongs(); //show total number of songs
        showTotalDuration(); //show total duration
        showLongestSong(); //show longest song
    }
    public static void showTotalNumberSongs(){ //method that shows total number of songs
        System.out.println("Total number of songs:");
        if(alDataSong.size() == 1){ //check if there is only one song
            System.out.println(" -There is 1 song"); 
        }else if(alDataSong.isEmpty()){ //check if there are no songs
            System.out.println(" -There isn't any song");
        }else{ //else print total number of songs
            System.out.println(" -There are "+alDataSong.size()+" songs"); 
        }
    }
    
    public static void showTotalDuration(){ //method that shows total duration
        System.out.println("Total duration of the playlist:");
        System.out.println(" -"+getTotalDuration()); //print total duration calling getTotalDuration method
    }
    public static String getTotalDuration(){ //method that gets total duration
        ArrayList<String> alDurationList = new ArrayList<>();
        for(ArrayList<Object> alList : alDataSong){ //loop through songs list
            String strDuration = alList.get(5).toString(); //get song duration
            alDurationList.add(strDuration); //add duration to duration list
        }
        
        return calculateTotalDuration(alDurationList); //return total duration calling calculateTotalDuration method
    }
    public static String calculateTotalDuration(ArrayList<String> alList){ //method that calculates total duration
        int iTotalDuration = 0;
        for(String str: alList){ //loop through duration list
            String[] lisTimeList = str.split(":"); //split duration into minutes and seconds
            int iMinutes = Integer.parseInt(lisTimeList[0]); //get minutes
            int iSeconds = Integer.parseInt(lisTimeList[1]); //get seconds
            
            iTotalDuration += iMinutes *60 + iSeconds; // convert duration to seconds and add to total duration
        }
           
        
        return timeConverter(iTotalDuration, 2); //return total duration in hh:mm:ss format calling timeConverter method
    }
    public static String timeConverter(int iDuration, int mode){//method that converts duration to hh:mm:ss or mm:ss format
        
        if(mode == 2){ //if mode is 2, convert to hh:mm:ss format
            String strTotalDurationInHours = String.valueOf(iDuration / 3600); //get hours
            String strTotalDurationInMinutes = String.valueOf((iDuration % 3600) / 60); //get minutes
            String strTotalDurationInSeconds = String.valueOf(iDuration % 60);  //get seconds

            if(Integer.parseInt(strTotalDurationInHours)< 10){ //add leading zero if hours is less than 10
                strTotalDurationInHours = "0"+strTotalDurationInHours;  //add leading zero
            }
            if(Integer.parseInt(strTotalDurationInMinutes)< 10){ //add leading zero if minutes is less than 10
                strTotalDurationInMinutes = "0"+strTotalDurationInMinutes; //add leading zero
            }
            if(Integer.parseInt(strTotalDurationInSeconds)< 10){ //add leading zero if seconds is less than 10
                strTotalDurationInSeconds = "0"+strTotalDurationInSeconds; //add leading zero
            }
            return strTotalDurationInHours +":"+strTotalDurationInMinutes+":"+strTotalDurationInSeconds; //return duration in hh:mm:ss format
        }else{
            
            String strTotalDurationInMinutes = String.valueOf(iDuration / 60); //get minutes
            String strTotalDurationInSeconds = String.valueOf(iDuration % 60); //get seconds

            if(Integer.parseInt(strTotalDurationInMinutes)< 10){ //add leading zero if minutes is less than 10
                strTotalDurationInMinutes = "0"+strTotalDurationInMinutes;//add leading zero
            }
            if(Integer.parseInt(strTotalDurationInSeconds)< 10){ //add leading zero if seconds is less than 10
                strTotalDurationInSeconds = "0"+strTotalDurationInSeconds; //add leading zero
            }
            return strTotalDurationInMinutes+":"+strTotalDurationInSeconds; //return duration in mm:ss format
        }
        
    }
    
    public static void showLongestSong(){ //method that shows longest song
        String strMaxDuration = getMaxDuration(); //get maximum duration calling getMaxDuration method
        ArrayList<String> alLongestSongList = getLongestSongList(strMaxDuration); //get longest song list calling getLongestSongList method
        
        System.out.println("The longest song:");
        for (String str : alLongestSongList) { //loop through longest song list
            System.out.println("-"+str+"("+strMaxDuration+")"); //print song title and duration
        }
    }
    
    public static String getMaxDuration(){ //method that gets maximum duration
        String strMaxDuration = "";
        int iMaxDuration = 0;
        for(ArrayList<Object> alList : alDataSong){ //loop through songs list
            String strDuration = alList.get(5).toString(); //get song duration
            int iDurationInSeconds = calculateDurationInSeconds(strDuration); //convert duration to seconds
            if(iDurationInSeconds >= iMaxDuration){ //check if duration is greater than or equal to maximum duration
                iMaxDuration = iDurationInSeconds; //set maximum duration
                strMaxDuration = strDuration;// set maximum duration string
                
            }
        }
        return strMaxDuration; //return maximum duration string
    }
    
    public static ArrayList<String> getLongestSongList(String strMaxDuration){ //method that gets longest song list
        ArrayList<String> alLongestSongList = new ArrayList<>(); 
        for(ArrayList<Object> alList : alDataSong){ //loop through songs list
            String strDurationSong= alList.get(5).toString(); //get song duration
            int iDurationSong = calculateDurationInSeconds(strDurationSong); //convert duration to seconds
            int iMaxDuration = calculateDurationInSeconds(strMaxDuration); //convert maximum duration to seconds
            if(iMaxDuration == iDurationSong){  //check if duration matches maximum duration
                alLongestSongList.add(alList.get(1).toString()); //add song title to longest song list
            }
        }
        return alLongestSongList; //return longest song list
    }
    public static int calculateDurationInSeconds(String strDuration){ //method that converts duration to seconds
        
            String[] lisTimeList = strDuration.split(":"); //split duration into minutes and seconds
            return Integer.parseInt(lisTimeList[0]) * 60 + Integer.parseInt(lisTimeList[1]); //convert duration to seconds and return
        
    }
    
    public static void generateAllSongsHTML(){  //method that generates HTML with all songs

        try{
            
            TransformerFactory tfFactory = TransformerFactory.newInstance(); //create transformer factory
            //XSL with style for HTML
            String strXSL = """
            <?xml version="1.0"?>
            <xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0">
            <xsl:template match="/">
                <html>
                <head>
                    <style type="text/css">
                            *{
                                padding: 0;
                                margin: 0;
                            }
                            table{
                                margin: 25px auto;
                                border-collapse: collapse;
                            }
                            td, th{
                                border: 1px solid gray;
                                text-align: center;
                                padding: 5px;
                            }
                            tr:nth-child(even){
                                background-color:rgb(162, 175, 142);
                            }
                    </style>
                </head>
                <body>
                    <table class="tfmt">
                    <tr>
                        <th style="width:60px">id</th>
                        <th style="width:250px">title</th>
                        <th style="width:175px">artist</th>
                        <th style="width:250px">album</th>
                        <th style="width:60px">duration</th>
                        <th style="width:100px">genre</th>
                    </tr>
                    <xsl:for-each select="playlist/song">
                        <tr>
                        <td class="colfmt">
                            <xsl:value-of select="id" />
                        </td>
                        <td class="colfmt">
                            <xsl:value-of select="title" />
                        </td>
                        <td class="colfmt">
                            <xsl:value-of select="artist" />
                        </td>
                        <td class="colfmt">
                            <xsl:value-of select="album" />
                        </td>
                        <td class="colfmt">
                            <xsl:value-of select="duration" />
                        </td>
                        <td class="colfmt">
                            <xsl:value-of select="@genre" />
                        </td>
                            
                        </tr>
                    </xsl:for-each>
                    </table>
                </body>
                </html>
            </xsl:template>
            </xsl:stylesheet>
            """;

            // Guardar XSL en archivo
            File fXSL = new File("files/playlist.xsl"); //create XSL file
            try (FileOutputStream fosXSL = new FileOutputStream(fXSL)) { //create file output stream
                fosXSL.write(strXSL.getBytes()); //write XSL to file
            }

            System.out.println("File XSL playlist.xsl created successfully"); //print success message
            
            DOMSource dsSourceHTML = new DOMSource(dDocument); //create DOM source from document
            StreamResult srHTML = new StreamResult(new File("files/playlist.html")); //create stream result for HTML file
            Transformer tHTML = tfFactory.newTransformer(new javax.xml.transform.stream.StreamSource(fXSL)); //create transformer from XSL file
            tHTML.transform(dsSourceHTML, srHTML); //transform document to HTML file
 
            System.out.println("File HTML 'playlist.html' created successfully"); //print success message
        }catch(TransformerException | IOException ex){ //catch exceptions
            System.out.println("There is an error"); 
        }
    }
    public static void generateShortSongsHTML(){ //method that generates HTML with short songs
        generateShortXML();  //generate short XML document
        saveShortSongs();//save short songs to XML document
        generateShortHTML(); //generate HTML from short XML document
        
    }
    public static void generateShortXML(){ //method that generates short XML document
        try{
            dbfShortFactory = DocumentBuilderFactory.newInstance(); //create factory
            dbShortBuilder = dbfShortFactory.newDocumentBuilder(); //create builder
            diShortImplementation = dbShortBuilder.getDOMImplementation(); //create implementation

            dShortDocument = diShortImplementation.createDocument(null, "short", null); //create document with root element "short"
            dShortDocument.setXmlVersion("1.0"); //set XML version
            
            Transformer t = TransformerFactory.newInstance().newTransformer(); //create transformer
            t.transform(new DOMSource(dShortDocument), new StreamResult(new File("files/short.xml"))); //transform document to XML file
            
        }catch(ParserConfigurationException | TransformerException ex){ //catch exceptions
            System.out.println("There is an error: error to create the xml document");
        }
        
    }
    public static void saveShortSongs(){ //method that saves short songs to XML document
        if(alDataSong.isEmpty()){//check if songs list is empty and return
            return;
        }
        
        try{
            for(ArrayList<Object> alList: alDataSong){ //loop through songs list
                int iDurationInSeconds = calculateDurationInSeconds(alList.get(5).toString()); //convert duration to seconds
                if(iDurationInSeconds <  60){ //check if duration is less than 60 seconds
                    
                    Element eSong = dShortDocument.createElement("song"); //create song element
                    eSong.setAttribute("genre", alList.get(4).toString()); //set genre attribute
                    dShortDocument.getDocumentElement().appendChild(eSong);//append song element to root element

                    //create and append id, title, artist, album, and duration elements
                    Element eId = dShortDocument.createElement("id"); 
                    Text tId = dShortDocument.createTextNode(alList.get(0).toString());
                    eId.appendChild(tId);
                    eSong.appendChild(eId);

                    Element eTitle = dShortDocument.createElement("title");
                    Text tTitle = dShortDocument.createTextNode(alList.get(1).toString());
                    eTitle.appendChild(tTitle);
                    eSong.appendChild(eTitle);

                    Element eArtist = dShortDocument.createElement("artist");
                    Text tArtist = dShortDocument.createTextNode(alList.get(2).toString());
                    eArtist.appendChild(tArtist);
                    eSong.appendChild(eArtist);

                    Element eAlbum = dShortDocument.createElement("album");
                    Text tAlbum = dShortDocument.createTextNode(alList.get(3).toString());
                    eAlbum.appendChild(tAlbum);
                    eSong.appendChild(eAlbum);

                    Element eDuration = dShortDocument.createElement("duration");
                    Text tDuration = dShortDocument.createTextNode(alList.get(5).toString());
                    eDuration.appendChild(tDuration);
                    eSong.appendChild(eDuration);
                
                }
            }
            Transformer t = TransformerFactory.newInstance().newTransformer(); //create transformer
            t.transform(new DOMSource(dShortDocument), new StreamResult(new File("files/short.xml"))); //and transform document to XML file
            
        }catch(NullPointerException | TransformerException ex){ //catch exceptions
            System.out.println("There is an error");
        }
        
    }
    public static void generateShortHTML(){ //method that generates HTML from short XML document

        try{
            
            TransformerFactory tfFactory = TransformerFactory.newInstance(); //create transformer factory
            //XSL with style for HTML
            String strXSL = """
            <?xml version="1.0"?>
            <xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0">
            
            <xsl:template match="/">
            <html>
            <head>
                <style type="text/css">
                    * {
                        padding: 0;
                        margin: 0;
                    }
                    body {
                        font-family: Arial, sans-serif;
                    }
                    table {
                        margin: 25px auto;
                        border-collapse: collapse;
                    }
                    td, th {
                        border: 1px solid gray;
                        text-align: center;
                        padding: 5px;
                    }
                    tr:nth-child(even) {
                        background-color: rgb(162, 175, 142);
                    }
                    td {
                        color: green;
                    }
                </style>
            </head>
            <body>
                <h2 style="text-align:center; margin-top:20px;">Short Songs (Less than 1 minute)</h2>
                <table class="tfmt">
                    <tr>
                        <th>Id</th>
                        <th>Title</th>
                        <th>Artist</th>
                        <th>Album</th>
                        <th>Duration</th>
                        <th>Genre</th>
                    </tr>
            
                    <!-- Bucle sobre las canciones cortas -->
                    <xsl:for-each select="short/song">
                        <tr>
                            <td class="num">
                                <xsl:value-of select="position()"/>
                            </td>
                            <td>
                                <xsl:value-of select="title"/>
                            </td>
                            <td>
                                <xsl:value-of select="artist"/>
                            </td>
                            <td>
                                <xsl:value-of select="album"/>
                            </td>
                            <td>
                                <xsl:value-of select="duration"/>
                            </td>
                            <td>
                                <xsl:value-of select="@genre"/>
                            </td>
                        </tr>
                    </xsl:for-each>
                </table>
            </body>
            </html>
            </xsl:template>
            
            </xsl:stylesheet>
            """;

            
            File fXSL = new File("files/short.xsl"); //create XSL file
            try (FileOutputStream fosXSL = new FileOutputStream(fXSL)) { //create file output stream
                fosXSL.write(strXSL.getBytes()); //write XSL to file
            }

            System.out.println("File XSL short.xsl created successfully");
            
            DOMSource dsSourceHTML = new DOMSource(dShortDocument); //create DOM source from document
            StreamResult srHTML = new StreamResult(new File("files/short.html")); //create stream result for HTML file
            Transformer tHTML = tfFactory.newTransformer(new javax.xml.transform.stream.StreamSource(fXSL)); //create transformer from XSL file
            tHTML.transform(dsSourceHTML, srHTML); //transform document to HTML file

            System.out.println("File HTML 'short.html' created successfully");
        }catch(TransformerException | IOException ex){ //catch exceptions
            System.out.println("There is an error");
        }
    }
    
    
}
