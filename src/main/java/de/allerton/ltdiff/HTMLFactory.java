/************************************************************************
 *                                                                      *
 * This file is part of the de.allerton.ltdiff package.         *
 *                                                                      *
 * Any use without the author's permission is prohibited.               *
 *                                                                      *
 * Copyright James J. Hunt 1997--2009                                   *
 * Neue Straße 33, D-76297 Stutensee, Germany                           *
 *                                                                      *
 ************************************************************************/
/*
 * $Source: /home/rce/archive/src/java/de/allerton/widgets/HTMLFactory.java.rca $
 * $Revision: 1.8 $
 * $Aliases: Release_6.0.2,Release_6.0.3,Release_6.0.4,Release_6.0.5,Release_6.0.6,Release_6.1.RC1,version 6.1.RC2,Release_6.1,Release_6.1.1,Release_6.1.2 $
 * $Author: jjh $
 * $Date: Sun Oct  4 00:05:37 2009 $
 * $State: Released $
 */

/*
 * [reuterj] The code for this class was originally taken from
 * the SysExEdit utility, adopted to RCE and extended.  The SysExEdit
 * utility (which has not been published yet) is copyrighted by me
 * (Juergen Reuter) and will be distributed under GNU public license
 * (GPL).  For the code of this class, I assigned the copyright to
 * James J. Hunt, provided that the copyright terms of the SysExEdit
 * utility are not in any way concerned or affected by the copyright
 * terms of the code for this class.
 */

package de.allerton.ltdiff;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;

import javax.swing.text.BadLocationException;
import javax.swing.text.html.HTMLDocument;
import javax.swing.text.html.HTMLEditorKit;

/**
 * This class contains methods that utilize the creation of HTML documents
 * by either reading HTML from a file; this class further contains some
 * often used static HTML pages (such as the "Not Found" error page).
 * @author James J. Hunt
 */
public class HTMLFactory
{
  /**
   * Contains a HTML document with a "broken link" message.
   */
  public static HTMLDocument Error404 = errorPage("Error 404", "Not found");

  /**
   * Creates a HTML error page with the specified message.
   * The message is included in the body of the error page and may
   * contain any markup that is allowed within the body of a html
   * page.
   * @param title The title of the html page. The title is put between the
   *    tags "<TITLE>" and "</TITLE>" in the header, and at the beginning of
   *    the body between "<H1>" and "</H1>" tags. If title equals null,
   *    the String "Error" is used.
   * @param message The message to be put into the body of the html page.
   *    If message equals null, the String "An error occurred" is used.
   * @return The HTML document or null, if no valid HTML document could
   *    be created with the given title and message.
   */
  public static HTMLDocument errorPage(String title, String message)
  {
    if (title == null)
      title = "Error";
    if (message == null)
      message = "An error occurred";
    StringBuffer html = new StringBuffer();
    html.append("<!DOCTYPE HTML PUBLIC \"-//W3C//DTD HTML 3.2//EN\">\r\n");
    html.append("<!--NewPage-->\r\n");
    html.append("<HTML>\r\n");
    html.append("<HEAD>\r\n");
    html.append("<TITLE>" + title + "</TITLE>\r\n");
    html.append("</HEAD>\r\n");
    html.append("<BODY BGCOLOR=\"#ffffff\">\r\n");
    html.append("<H1>" + title + "</H1>\r\n");
    html.append("<P>\r\n");
    html.append(message + "\r\n");
    html.append("</BODY>\r\n");
    html.append("</HTML>\r\n");
    HTMLDocument document = null;
    try
      {
        document = fromString(html.toString());
      }
    catch (IOException e)
      {
        System.out.println("Warning: could not create error page: " + e);
        System.out.flush();
      }
    return document;
  }

  /**
   * Reads an HTML document from the specified reader.
   * @exception IOException If an I/O exception occurred.
   * @return The HTMLDocument that has been parsed.
   */
  public static HTMLDocument fromReader(Reader reader)
    throws IOException
  {
    HTMLEditorKit kit = new HTMLEditorKit();
    HTMLDocument document = new HTMLDocument(kit.getStyleSheet());
    try
      {
        kit.read(reader, document, 0);
      }
    catch (BadLocationException e)
      {
        throw new IOException("bad location in html page: " + e);
      }
    return document;
  }

  /**
   * Reads an HTML document from the specified string.
   * @exception IOException If an I/O exception occurred.
   * @return The HTMLDocument that has been parsed.
   */
  public static HTMLDocument fromString(String s)
    throws IOException
  {
    StringReader reader = new StringReader(s);
    return fromReader(reader);
  }

  /**
   * Reads an HTML document from the specified file.
   * @exception IOException If an I/O exception occurred.
   * @return The HTMLDocument that has been parsed.
   */
  public static HTMLDocument fromFile(String filepath)
    throws IOException
  {
    FileReader reader;
    try
      {
        reader = new FileReader(filepath);
      }
    catch (FileNotFoundException e)
      {
        throw new IOException("could not load html page: " + e);
      }
    return fromReader(reader);
  }
}
