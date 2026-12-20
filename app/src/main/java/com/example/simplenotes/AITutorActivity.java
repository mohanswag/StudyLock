package com.example.simplenotes;

import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.speech.RecognizerIntent;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Locale;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AITutorActivity extends AppCompatActivity {

    private static final int PICK_MODEL = 501;
    private static final int PICK_ATTACHMENT = 502;
    private static final int CAPTURE_PHOTO = 503;
    private static final int VOICE_INPUT = 504;

    // Embedded transparent icons supplied for StudyLock AI.

    private static final String STUDY_MIC_BASE64 =
            "iVBORw0KGgoAAAANSUhEUgAAAEAAAABACAQAAAAAYLlVAAAFKUlEQVR42u2ZW4iVVRTHf3vv7zjOeMshwi6okGE3KYzQHkwkwYcM" +
                    "KgqlejFQFAKzXnqyR1+SCCJ6C8oEXwwJxR4qX7pARCqRiihaOBqK9uDtfJe9evjW2bPPnBnnO7chyb2ZM5xzvrXXf6299tr/tQ7c" +
                    "Gf/3YbqSLaUFmXrgFtcExXVqiulIxlIAjoXMImeEywrKT92mLeEjjnKNgpQRDrKB6dDklT6qH+RDbiI6vf4/wsr+QzAYZvMdgicl" +
                    "p9CZUUe4ybp+Q3BY9iHcIMc3zZwUT9ZfLzhgI8JNCgo8BRkFORmegpwU4RiD4Xj2wf2zOIMnw+MpQhQIOZ4CT4bwZr984IC1qqxU" +
                    "/w/vsoLnOYBQ4BXaoS7T24QjAXbgSRXAdVaHpHQA0Y0QLjOvPxAc8AVCXV39DTANxwCwKmyDkPIoYKun1HZGLZIYwWogGi6Q4sKN" +
                    "0NbN0B6AWEUeEq90cx3ZjvOhmeSTvgJoeMF04vReAWhVLFMLwLS8MvVb0Ag+6S69tNrmIjVFV3TGYhF9zo9HWJJxbct7tgV+MpaU" +
                    "tCwr3M0aFTPkfM2NCgHYkB37/kmWkGHx1DjFjy3PtACwFDzCrsiC+ZxrFYtSkJkwBhw5m9gS3n/L6skBAOTkCAbBcqWNGBgPxlVy" +
                    "MhJyalytHoQJXgEMMP0W4TXKXKkicaQyR4HEIyfqTYSeybwV2RpbE37sNjsdQQ5lGjaFEgwDBglSPZqgB8UCkYhiIAf+nJd3hWspIU" +
                    "Tx3YpntrgGtcCVkChqJ1b1QBIMAlruuCBYb50bc/RO4eZC+bWcoq9vECBRYhRzjCBQyCwZOwIIJ/qkriM8B0TirBSBF2aqQYDDM5" +
                    "TRGRMiFTTljS8zrCJn3eAgu5qnQtRXhrgpgbxycHFUCO8CuJ7qEDNisn8kpGhEJJasmTTjBLn04wvKFUrYT7bDW6mgDvI8r9PAXP" +
                    "hOTsSNgfQYhnSdGfC0ocsD/iiucZrnZtWWC5stxyV3eHRS2GORxCyKPKKCcjRch5PTjZYlhKqnQ9xbOnKl03GGr8prjLmufpED4O" +
                    "mMHHuveiSUsQ/mBNtMcJ8FXYgBxhXbUIaCjZFoRThJ9wOGyUdJ7iU45xDU/KRb5nIzPGqF8Xaogcz9kQGxV9MMyIihakCB9oWJmo" +
                    "OTHAIpbxBPcEtUbzKCzmopZupfx71e1v+OCdEIhltJdL2MAY3JjkbSLqvoATwf4Mz1mG26sYDY4hjkaFWI6wPdhp1FaLxUYLl755" +
                    "jONB0lNHWN9+vViehTLSRyHs5n61srknZLAaI/AalxBSlUsRvuysXHXA1mipMtGc423mNlnsovS6jL2aH0clfme4yUttQtjZBCFF" +
                    "EE6zgxURDEhYzAYOauaInz7PQ7e+Acyk3bBP2EKhi5Qnvozmc5zhbzJgLveyiEFlk43LN2MaI7zIL7hbkppJG3JlYhbNaoX2QuL2" +
                    "hKjbG52SRrfkMA+3d/gmhvAyIwhFFJTl4WzM5k/rCMLnzO1Vr8QBD/CZpuZ6pK55lpAE4QSv9qDwGwMBlrEn9Afzpj5ZeSWX3xxj" +
                    "K7P1Ouppi6oE8Tjb+Znr2qJszFL1n+ziJSVhfWlTjfLgB1nLnnBXeC6yheXMaboT+tYlb0T1K3oycoTDYatGlVcE0e4hKWu9Gp6Z" +
                    "kRLHAPmYQlaq5/xOSvOiqegUCopQBXddnlcF4fEY/eu4R9I5gATLNI33od42KKp1R65wnBSL4DjZ7e8fnZ0HF7oI5c8Wt+cwPZK9" +
                    "Xe2/M/4D41/nPKPkua4w1wAAAABJRU5ErkJggg==";

    private static final String STUDY_LINK_BASE64 =
            "iVBORw0KGgoAAAANSUhEUgAAAEAAAABACAQAAAAAYLlVAAAFuklEQVR42u3YW4xdZRUH8N++zHScKVqKmLYDjKmJNdHBRpAwRZ+E" +
                    "qAnGC1EwxgcTJb4Q6zXG+OAlMZGAL0pQITHRSKMmqEFuIW0wIJBYhECn8dIoiKJIqWmd4pyzL58P+5s9Z86czpyRTh901n6aM3t/" +
                    "/3Vf//WxIRuyIRvy/y7JaT8xlSAR4nMGJZUv+y2TnRkPJFIVmLLDeUY97xlPexEp6vW2HXb5skfMtc7v+INbXRE9sc55tNVNTkbg" +
                    "UlehbBW5z2VtbqyL9Yk3O9oCV0qVSqVQ6CgEhS8gjZ7qS5K1gWUSiSCRyVqbUuN2G1VJ1WoBtVoml6qkLneuOwcpMLxkp3Dhwu97" +
                    "HBJ6HN88hUqt0hFcP8jgZEjLm4qe9la7bfdKJz3rsAc9ooxKlLb6sbf5pQNmzXuVPa60TRAkgsqIq9wui9WyJtvh/fYr+uwLnrDX" +
                    "BDI5zjKz5MttrlerVWql2lO2SNaajBl2uVsQVLoxwwuFrkoQPOnynlCkcpksqsTVOkqVWiH4FAPa1QqS4+2OCjHDa5VSEY+slbqC" +
                    "ymeQS/tinBjFJwRF9MGs0bX4IMd7dASd6MrukgQr1WqFSvA55AOOzvGAoBtVnhm+9nK8T0elVKpiBhQOe9BvHI9/NYoVgvcOPDrH" +
                    "NYJuDMJnhw1CY303uq5x9V990bRNyEz5iMeF6IVS7TnbJMtqPcUFTghRzVuG80COd0frF+r4dtv73hr3rTYUHcFNpzh81KygVAh+" +
                    "NIwCi/CFKsLfDEakkvg0jvjxZbDelygkXLOstCVKPrUWBBn4+wpctfJPjaSyypGUA98QIdwV7l0U4wRZ/aRW4bTUFMrxTR63bwn+n" +
                    "rfNkwNsXxQwv1O5qh3Nvq75MrY4q3rhyEqa40Am1QtkDn0sj/E43u8OnjcR6TiQeimEInjbRp2ZOzJSmCj60kgcSqU0OxqotzQu+" +
                    "2w7SRGLSU7ELfDuqm+PrrQJzdi5RIMO0uTiggzlTy3zUp+11Eb5JvVt6qESOjwtO6ijNmWyz4PMxYEHHdA9AigkHY7EWgp/2258v" +
                    "sb+y2V5BKqiNus3HpPRw23FBJpPKbG5/fUGilqilOj3hrI35iYuUETT4xuqdr9G2qzZrYkljyWNfn1cqlS5ug7PD8zEw9xuJX6QY" +
                    "c2fbhDuCH6xcARm+F8FLwQf6PJThg4JODM+1sRckmHGvQ75vR4RO8TJ3x9xoZsgR5w7olH1J+KigVAqOGOubWymmY2/oCu5r7Wne" +
                    "2tTTeBhzVxxiDfwL3rhS+jUfnuMfbc/et8xdCUY9qVbGAfUOjETvpG269sIvWH/MpasNoQTnOR5pR5Mu+YAgfSX2vYbhnB/bs1im" +
                    "iRGM+UVbS431M6vPwASTqyiQYsqJSEdKwSEXxq8XWfKk/VHJoa1fDMFzK4RgwQdfis5tVDjuq3a2/5/0Sc+2PKEQHBvG+kULmySs" +
                    "BH8yPoA8JVJjHmo5UkPD/+VX9vmh+x3toSmF4J/2DA+f4daeMrxm4KcpzvdHwXwPG1p8FqhXd63wjQLvio2oVDti64DPm0p+nUMt" +
                    "Ua0iSy4iba3j4H1muNj3Hp2YcCTCN5W+GblMKpG2xZbiHPviKtrRjftgGZUIgntMrZWCN69fuySDH3ZJ3zsv71kzr3RAvWxZCR71" +
                    "4WE3z2TA+nnAW+L4KI0o/MwdDjtqq12ucrGP2h9bToVLXGHGq71Cas6f/dq9HlBLJP/NtUSK1/h79ELDchpHz7WL57zrli2sIzY7" +
                    "Kzbjl3ghkWHGsbaTlbpx1tdxMasEP3epEYlUGtmSnsXsJV5FZHiTWUGtE0l3w2hqpdK8UnDQlp4rhwWmfJokw9m+aT6upIVuj/XB" +
                    "v93g7NMJeKprpze4we+WXDpUfu9Gr++xet0uKhcu3sa91m7bZSp/84TfehG5er2v3rSryPIApacPIhmqPy4C1mf6+nVDNmRDNuR/" +
                    "X/4D8Mr+rm/fZ9cAAAAASUVORK5CYII=";

    private static final String STUDY_CAMERA_BASE64 =
            "iVBORw0KGgoAAAANSUhEUgAAAEAAAABACAQAAAAAYLlVAAADi0lEQVR42u2ZPWgUURDHf+/tZi8RPzBRMKKNJPiJgiAYGxVLQQVB" +
                    "lDSBFApWYmGrRcRCrAJpbKwsTGOhgpY2FgqiEYWAIBJULCKJH8ntvjcW2Zy7d3t7u3u32NxMd+yb+c97M/Of9w660pWu/GdRBVao" +
                    "pqsEQcoF7GT4QpW3AwpBsZMNiXEqlpnlV/hdCaKBMV6zFG51owZ85AaVlENq0/01BMGmqCBM46LLcH+AAB8fkwIgYBlhPFO21Ayn" +
                    "ZfuqOsAoDrZFbBqNZQwF6DobuXK9Eb/HDIKPSd0Bi8Hym+GGBHeT90QnRK4xGKBCBY8KFfro4Qh7sGFU6ZUS0MdpeujDwwttuASY" +
                    "pKpLNnaUUQ5Eik1hGWAzgs5QYIJikblacIJiiVke8ABJL1GFxmOySZGtZLnNpMkWnjKYmndo4C5CQJWgTk1G16uZUL/ep4rwivXo" +
                    "ZofoAKcQqqEziUVkO6BLCLeal6gGnmDxa5vYaQABhjk2RHNPR87fso69qPC3OK9Jh9qZYiv7on7jCdFLb8n0L4AXbw/1fJ7HmEXC" +
                    "nqlzgmgbgAWciFuLzdr9oTmArPOBwQW+8IaPWAbZzxAaW2jCirke4BvSstcbhBecZ1Nt7RpOMI20XGsxCMeSCzEbAEOAcD00oHAi" +
                    "3H+OHxngtwVgxf1FQONEaEmF/HmY+ZAPSwIQIEwAPYlZ7wGnMKkjS1sAAoR3eOHcm0TLLnAfoZodQN76naIauk8qWYviDn4m0s4N" +
                    "QHD5xSMUNrU7vOQtTjkA4AOfatzezJ7wMoRSAoAFbHg5SesmX/M0pHzzu8lkWudhT52rU/bjYFua35L3wpEdwG52pDKfwuByKI/d" +
                    "PAAC+jiJpKzRwCH2YcvJAYVwmTUpEBTCVZyyAGgMQ0xgYpNAtBUHXOAspthkkI2MfIQrUMcHq2R0nMUWV7cO0fFt1tYc/5vyx/lZ" +
                    "Nh2vqI/wnktsr63dyBmeFRtI3ELDtc8uppjnA98R1jPMNsAUeRlxC2WLi0HYyEikR0pnhtI81WNrlKOLP8m4bb2ZFYo57iWOvEq1" +
                    "9IdR4U8yAEGzwBskO5fnFovwmZnovKDrtmYS1bGraKMEaO7xMzoxObGRQzPLACMIpuljZHG1eDznEqZ5gAqN4iZBCe4F4SH99Xmn" +
                    "EtPkIKMcxOvgUQizTPMYwjtkB8e0vE/9mW7DOnX4Lt66TPcPmq50pSuN8hekPSvFP7KY2gAAAABJRU5ErkJggg==";

    private static final String STUDY_PROFILE_BASE64 =
            "iVBORw0KGgoAAAANSUhEUgAAAEAAAABACAQAAAAAYLlVAAAHm0lEQVR42u3ZW6xcVRkH8N/ee84pUKA3aimXUwooCAlKJWIRvAaD" +
                    "JgREwEtACEZMQPHBWwi3B5uIJipiNIKmhIsG9QUxGIRgCIXUiq1oyqVgCxwot1pPhbbMzJ69lw97nc3MdM6lpfDUtZKTmTl7re9b" +
                    "3239/99mz9gz3uxI3v7liVSCUtn1PcT5Fp82m0LlhuytskAqUYCDHWuJEYvNRaLlGc9b618e1wGZcvfaIonnOsw33G+sNnfvbPun" +
                    "65wS12S7T3y11QlurkV3tDS1e2ZeK7LKhYajzXbD2VMc6qYoINfW1tJS9Jw+j0q0dQTBGqfvDjuk4EteEpRyHXl90sKYjR71tFds" +
                    "rxVpdlnjNvPfnAopZrop+reoRT/qeudbYqHZhu1rriN9ylXusy0+25FrCZ50Mhq77vkFHhTkCoWOoO1WHzU84ZqjXGGDIGjpaAq2" +
                    "OQeNnY+GFAdaI2gr49lvt6TO9oZUUs9UVleIOb7l5WiztlLhPAztrPjELA8LWlH8RmdHu/SWoqTnWxrNPeIOQaeeZ+2cIxINibsE" +
                    "TYWW4EGHYSgG5XhlyLrEpj2r4RpBoaOjtNWSOqSn6f1rusTfYR8MdZ01q4XtVX/OuqyRynChjlxHW/C42dOtCymWKuqldxvqS6YM" +
                    "Qz7jViut84h7XG5xXTPeuBW4KOZES/Dz6aZkasgqQVtbsM68AeJP8XBfGR5zeQzLXhWWCfJYoD44HRUaOL9e1HTiAPHnaNVPtLTl" +
                    "mkrB7Wb0mLm6Qe6rD3O/dKo4SCSGrVXKtQXf7YveDCfHBKscFKIqHa8LbugLtRRHe01HRy44bSobZDg7JlBhg/36Aic1bI2gpVAI" +
                    "NlnhsXg9VZ7+yACLXStoawnumioXUtypjCa7bMBmZwpyHR3BDxyEGc4wKsTie2efiERigU1KuVLT0ZOpkGLEq7H0vGhuX1BlWF6r" +
                    "98O6ZHG8rUodwX8d2AdzMlwvaGkLvj1ZScrwxdpcN/SdP0FiVayOYw6SasSo4eZYfINTdrBbYqkiuujefgukfSKWCrUrdiwbw2bF" +
                    "J0e9ooyYoJR6DJSY3bemFKy2Lpbw95qv7N65u4QWEkskEg1jVgu9j6KjFT8dYO96baI0vz5Cq0+BINP2UFRmnnf3HjvteXR/hyBg" +
                    "nZclPcAySBXWC+g4yBlKDZkhuf2cGQtwy7Nxh96xOiqQOHIQ5hnX/lDz4+JnBVnfVgn+Ei/gwnU+LlfIzfUbRygFwVrr+xSvxgak" +
                    "Ag7vDdJGz/b7G4qLNw4I0lLi964xV8A8f3anteY43SKFTCFxo45GBOdv2I7NglSJ+QMtFCP3pIj9gu8MTJcMlwpaXdiwKkOllmCl" +
                    "vQbceSkW2ypoC37ZmyWDikLl5UGjkPmZnxqWKBVyuVwh6Bi2wXmaA85X7VcMPvlEVWnBBL+XUpdZJhiWGZLJZBqGrPAJ66OZkx3Y" +
                    "1zwz46cwkQIB2+vEWziBp6qsv8pJbvGcjlRqqwdd7GNRfLJDECaYJYtU9tWJgjBgo80xow+NZWWwFTIPu8BsiyywzXNGIxwpB2YA" +
                    "LIpBXOVDGKQAbPaC+RIcZY6xgdtVZHwIW2ypd0kjNS8HmDnB+2Il4d+TX8a/jiCq9KGaknY7bCpEsyOBr+rG3wS54FUjE7mgGit9" +
                    "QVDIfNIDfVtlCixwkvdYbHY0eHVJ5UY94wGPKKIz3lAgONpx8dsTnp/QTVIco6XUFjxp767ruAKc7/ILL05AzitStsLnJT2ZnuHK" +
                    "GpZ9f3KGkEg9VD98br1RpcY3/S+WnTwiwt7Zisz4Hu+sxSRS+3qqduwHJsdEGb5SK/D32HCp7vxbBGXEgnms/N2z0IowNXjJh6MK" +
                    "DVwSMUbpr1O1eBLM8WINSi+OXZ/EbwXNSDQqGr7FWNfcWjuhIjOvWRqzY55RZQRsF0xN0TJcFQ1W2GREiqsFr9c4+A7nOMbBFnbN" +
                    "xU62zPM1KQ1GvcMQbohOK601sw/kTRAFszxT2+ABHKsVmxPBeqdOsvpAy7u40HJ8NoLYtuBzEaBNgxme27XNj/xOiF2PJ4xEhtxN" +
                    "zscJemXc70WRhW2+ZpMy7vMnaQ9/nEKF2+pOR6hZ7uvePwXTrwrV3dERRc0YCpsd3scdp3DDHGtjn6OjiDf5r6bRaMgkjtdUKCLB" +
                    "rcx/VjzYNDslVUnaFCF4qVQoHIcZk55ivGvwx67GTktw5c43qzIsNSbIlUodhZ84oDZ0LxPujgHOskEZeyNtwbUx+ZLpRUD3LbHU" +
                    "C7FLVHn0WVc4okds2gPB9vFp90auUEaisqxuUu2kApUKR1opKOQxu4PX/MGllkSKUo0ZFjnDjz1Rt+kq02/35al6ZMkUjijMdK2v" +
                    "Io+wZTiiw5eN+o9cZl8jFpoZfy8lSsNY4xKraiS0i83rKuROjR2RPLZj232N2hDZcTveBcEWV9t713w/uFM+7CKru0S1NDW1Yt+4" +
                    "Gb9V/9/kuhgpu61jnsW/p7nF6CR4YLsVvu6QuiLsxhcWiTS+rpjtBCc61lHmxsQLtnna4/5hlaei8DAhpH1T74wyohpVj3C8KLVj" +
                    "iI5j47AzHt61V1ahVmQ8WNOY/2/bS7dkB/q1Z+wZuzT+D45k1Qi7GVUuAAAAAElFTkSuQmCC";


    private TutorStore store;
    private OfflineTutorEngine engine;

    private FrameLayout screenRoot;
    private LinearLayout mainLayout;
    private LinearLayout messages;
    private LinearLayout drawer;
    private LinearLayout welcomeLayout;

    private ScrollView chatScroll;
    private EditText questionInput;
    private TextView statusText;
    private TextView drawerRecentTitle;
    private TextView attachmentInfoText;

    private String pendingAttachmentName = null;
    private String pendingAttachmentText = null;
    private String pendingAttachmentMime = null;
    private Bitmap pendingCameraBitmap = null;
    private boolean pendingImageAttachment = false;
    private boolean attachmentLoading = false;

    private Button sendButton;
    private Button javaButton;
    private Button sqlButton;
    private Button pythonButton;

    private String subject = "Java";
    private String mode = "Comprehensive";

    private boolean modelReady = false;
    private boolean busy = false;
    private boolean drawerOpen = false;

    private String lastAnswer = "";

    private int mockIndex = 0;
    private String currentMockQuestion = null;

    private int backgroundColor;
    private int surfaceColor;
    private int textColor;
    private int secondaryColor;
    private int accentColor;
    private int softAccentColor;
    private int inputColor;
    private int dividerColor;

    private final ExecutorService importExecutor =
            Executors.newSingleThreadExecutor();

    private static final String[][] MOCK_QUESTIONS = {
            {
                    "Explain method overriding in Java.",
                    "Explain constructors in Java.",
                    "What is polymorphism in Java?"
            },
            {
                    "Explain the difference between WHERE and HAVING.",
                    "What is a primary key?",
                    "Explain SQL joins."
            },
            {
                    "Explain the difference between list and tuple.",
                    "What is a function in Python?",
                    "Explain Python exception handling."
            }
    };

    private static final String[][][] MOCK_KEYWORDS = {
            {
                    {"subclass", "method", "runtime", "overriding"},
                    {"initialize", "class", "return", "overloading"},
                    {"overloading", "overriding", "runtime", "polymorphism"}
            },
            {
                    {"rows", "groups", "aggregate", "where"},
                    {"unique", "null", "constraint", "table"},
                    {"inner", "left", "right", "condition"}
            },
            {
                    {"mutable", "immutable", "ordered", "list"},
                    {"def", "parameters", "return", "function"},
                    {"try", "except", "exception", "finally"}
            }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        int savedTheme = getSharedPreferences(
                "study_ui", MODE_PRIVATE
        ).getInt(
                "theme_mode",
                AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        );
        AppCompatDelegate.setDefaultNightMode(savedTheme);

        super.onCreate(savedInstanceState);

        getWindow().setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        );

        store = new TutorStore(this);

        applyAppTheme();
        buildScreen();
        refreshSubjectButtons();

        engine = new OfflineTutorEngine(
                getApplicationContext(),
                new OfflineTutorEngine.Listener() {

                    @Override
                    public void onReady() {
                        if (isFinishing() || isDestroyed()) return;

                        runOnUiThread(() -> {
                            modelReady = true;
                            busy = false;

                            statusText.setText(
                                    "Offline AI ready"
                            );

                            updateSendButton();
                        });
                    }

                    @Override
                    public void onReply(String answer) {
                        if (isFinishing() || isDestroyed()) return;

                        runOnUiThread(() -> {
                            busy = false;

                            String result = answer == null
                                    ? ""
                                    : answer.trim();

                            if (result.isEmpty()) {
                                result = "The local AI returned an empty response.";
                            }

                            hideWelcome();
                            showTutorAnswer(result, true);
                            updateSendButton();
                        });
                    }

                    @Override
                    public void onError(String error) {
                        if (isFinishing() || isDestroyed()) return;

                        runOnUiThread(() -> {
                            busy = false;

                            statusText.setText(
                                    "AI error • Check installed model"
                            );

                            hideWelcome();
                            addBubble(error, false, false);
                            updateSendButton();
                        });
                    }
                }
        );

        restoreHistory();

        File modelFile = new File(
                getFilesDir(),
                "model.litertlm"
        );

        if (modelFile.isFile() && modelFile.length() > 0) {
            statusText.setText("Loading offline AI model...");

            engine.loadModel(
                    modelFile.getAbsolutePath()
            );
        } else {
            statusText.setText(
                    "Reference library ready"
            );
        }

        if (store.history().length() > 0) {
            hideWelcome();
        } else {
            showWelcome();
        }
    }

    private void applyAppTheme() {

        int nightMode =
                getResources().getConfiguration().uiMode
                        & Configuration.UI_MODE_NIGHT_MASK;

        boolean dark =
                nightMode == Configuration.UI_MODE_NIGHT_YES;

        if (dark) {
            backgroundColor = Color.rgb(18, 17, 27);
            surfaceColor = Color.rgb(32, 29, 45);
            textColor = Color.rgb(245, 242, 255);
            secondaryColor = Color.rgb(185, 178, 207);
            accentColor = Color.rgb(155, 112, 255);
            softAccentColor = Color.rgb(57, 44, 82);
            inputColor = Color.rgb(42, 38, 57);
            dividerColor = Color.rgb(75, 67, 94);
        } else {
            backgroundColor = Color.rgb(249, 249, 255);
            surfaceColor = Color.WHITE;
            textColor = Color.rgb(31, 27, 75);
            secondaryColor = Color.rgb(112, 106, 145);
            accentColor = Color.rgb(106, 64, 218);
            softAccentColor = Color.rgb(237, 230, 255);
            inputColor = Color.rgb(246, 244, 251);
            dividerColor = Color.rgb(225, 220, 241);
        }

        getWindow().setStatusBarColor(backgroundColor);
        getWindow().setNavigationBarColor(backgroundColor);

        getWindow().getDecorView().setSystemUiVisibility(
                dark ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        );
    }

    private int dp(int value) {
        return Math.round(
                value * getResources()
                        .getDisplayMetrics().density
        );
    }

    private GradientDrawable bg(
            int color,
            int radius
    ) {
        GradientDrawable drawable =
                new GradientDrawable();

        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        return drawable;
    }

    private GradientDrawable borderBg(
            int color,
            int strokeColor,
            int radius
    ) {
        GradientDrawable drawable = bg(color, radius);
        drawable.setStroke(dp(1), strokeColor);
        return drawable;
    }

    private TextView label(
            String value,
            int size,
            int color,
            boolean bold
    ) {
        TextView text = new TextView(this);

        text.setText(value);
        text.setTextColor(color);
        text.setTextSize(size);

        if (bold) {
            text.setTypeface(
                    Typeface.DEFAULT,
                    Typeface.BOLD
            );
        }

        return text;
    }

    private TextView centerLabel(
            String value,
            int size,
            int color,
            boolean bold
    ) {
        TextView text = label(
                value,
                size,
                color,
                bold
        );

        text.setGravity(Gravity.CENTER);
        return text;
    }

    private TextView iconText(
            String value,
            int size
    ) {
        TextView icon = centerLabel(
                value,
                size,
                textColor,
                false
        );

        return icon;
    }

    private ImageView createImageIcon(
            String encodedImage,
            int paddingDp,
            String description
    ) {
        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);

        try {
            if (encodedImage == null || encodedImage.trim().isEmpty()) {
                setFallbackIcon(image, description);
            } else {
                byte[] bytes = Base64.decode(
                        encodedImage,
                        Base64.DEFAULT
                );

                Bitmap bitmap = BitmapFactory.decodeByteArray(
                        bytes,
                        0,
                        bytes.length
                );

                if (bitmap != null) {
                    image.setImageBitmap(bitmap);
                } else {
                    setFallbackIcon(image, description);
                }
            }

        } catch (IllegalArgumentException error) {
            // Prevent an invalid Base64 icon from crashing AI Mentor.
            setFallbackIcon(image, description);
        }

        image.setColorFilter(
                textColor,
                PorterDuff.Mode.SRC_IN
        );

        image.setPadding(
                dp(paddingDp),
                dp(paddingDp),
                dp(paddingDp),
                dp(paddingDp)
        );

        image.setBackgroundColor(Color.TRANSPARENT);
        image.setContentDescription(description);
        image.setClickable(true);
        image.setFocusable(true);

        return image;
    }

    private void setFallbackIcon(
            ImageView image,
            String description
    ) {
        if (description == null) {
            image.setImageResource(
                    android.R.drawable.ic_menu_help
            );
            return;
        }

        if (description.contains("Profile")) {
            image.setImageResource(
                    android.R.drawable.ic_menu_myplaces
            );

        } else if (description.contains("Speak")) {
            image.setImageResource(
                    android.R.drawable.ic_btn_speak_now
            );

        } else if (description.contains("Attach")) {
            image.setImageResource(
                    android.R.drawable.ic_menu_add
            );

        } else if (description.contains("photo")) {
            image.setImageResource(
                    android.R.drawable.ic_menu_camera
            );

        } else {
            image.setImageResource(
                    android.R.drawable.ic_menu_help
            );
        }
    }

    private void buildScreen() {

        screenRoot = new FrameLayout(this);
        screenRoot.setBackgroundColor(backgroundColor);

        setContentView(screenRoot);

        buildMainContent();
        buildDrawer();

        screenRoot.addView(
                mainLayout,
                new FrameLayout.LayoutParams(
                        -1,
                        -1
                )
        );

        screenRoot.addView(
                drawer,
                new FrameLayout.LayoutParams(
                        dp(285),
                        -1,
                        Gravity.START
                )
        );

        drawer.setVisibility(View.GONE);
        drawerOpen = false;
    }

    private void buildMainContent() {

        mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(
                LinearLayout.VERTICAL
        );

        mainLayout.setPadding(
                dp(14), dp(12), dp(14), dp(10)
        );

        // Top navigation bar

        LinearLayout topBar =
                new LinearLayout(this);

        topBar.setOrientation(
                LinearLayout.HORIZONTAL
        );

        topBar.setGravity(
                Gravity.CENTER_VERTICAL
        );

        topBar.setPadding(
                dp(12), dp(8), dp(12), dp(8)
        );

        topBar.setBackground(
                borderBg(
                        surfaceColor,
                        dividerColor,
                        30
                )
        );

        topBar.setElevation(dp(5));

        TextView menuButton = iconText(
                "☰",
                30
        );

        LinearLayout.LayoutParams menuLp =
                new LinearLayout.LayoutParams(
                        dp(42),
                        dp(48)
                );

        topBar.addView(menuButton, menuLp);

        menuButton.setOnClickListener(
                v -> toggleDrawer()
        );

        TextView appTitle = label(
                "StudyLock AI",
                22,
                textColor,
                true
        );

        LinearLayout.LayoutParams titleLp =
                new LinearLayout.LayoutParams(
                        0,
                        -2,
                        1
                );

        titleLp.leftMargin = dp(12);

        topBar.addView(appTitle, titleLp);

        ImageView profileButton = createImageIcon(
                STUDY_PROFILE_BASE64,
                9,
                "Profile and settings"
        );

        profileButton.setBackground(
                borderBg(
                        surfaceColor,
                        dividerColor,
                        50
                )
        );

        topBar.addView(
                profileButton,
                new LinearLayout.LayoutParams(
                        dp(46),
                        dp(46)
                )
        );

        profileButton.setOnClickListener(
                v -> showProfileOptions()
        );

        mainLayout.addView(
                topBar,
                new LinearLayout.LayoutParams(
                        -1,
                        dp(64)
                )
        );

        // Status line

        statusText = centerLabel(
                "Reference library ready",
                12,
                secondaryColor,
                false
        );

        statusText.setPadding(
                0, dp(8), 0, dp(8)
        );

        mainLayout.addView(statusText);

        // Chat area

        chatScroll = new ScrollView(this);
        chatScroll.setFillViewport(true);
        chatScroll.setClipToPadding(false);

        messages = new LinearLayout(this);
        messages.setOrientation(
                LinearLayout.VERTICAL
        );

        messages.setPadding(
                dp(8), dp(12), dp(8), dp(12)
        );

        chatScroll.addView(messages);

        mainLayout.addView(
                chatScroll,
                new LinearLayout.LayoutParams(
                        -1,
                        0,
                        1
                )
        );

        buildWelcome();
        buildInputBar();
    }

    private void buildWelcome() {

        welcomeLayout = new LinearLayout(this);
        welcomeLayout.setOrientation(LinearLayout.VERTICAL);
        welcomeLayout.setGravity(Gravity.CENTER);
        welcomeLayout.setPadding(
                dp(18), dp(25), dp(18), dp(25)
        );

        TextView graduationIcon = centerLabel(
                "🎓",
                76,
                accentColor,
                false
        );

        welcomeLayout.addView(
                graduationIcon,
                new LinearLayout.LayoutParams(-1, dp(105))
        );

        TextView hello = centerLabel(
                "Hello!",
                38,
                textColor,
                true
        );

        LinearLayout.LayoutParams helloLp =
                new LinearLayout.LayoutParams(-1, -2);

        helloLp.topMargin = dp(12);
        welcomeLayout.addView(hello, helloLp);

        TextView description = centerLabel(
                "Ask me anything about Java, SQL or Python. " +
                        "I'll help you understand concepts and " +
                        "prepare for interviews.",
                17,
                secondaryColor,
                false
        );

        description.setLineSpacing(dp(5), 1f);

        LinearLayout.LayoutParams descriptionLp =
                new LinearLayout.LayoutParams(-1, -2);

        descriptionLp.topMargin = dp(12);
        welcomeLayout.addView(description, descriptionLp);

        messages.addView(
                welcomeLayout,
                new LinearLayout.LayoutParams(-1, -1)
        );
    }

    private void showWelcome() {
        if (welcomeLayout != null) {
            welcomeLayout.setVisibility(View.VISIBLE);
        }
    }

    private void hideWelcome() {
        if (welcomeLayout != null) {
            welcomeLayout.setVisibility(View.GONE);
        }
    }

    private void buildInputBar() {

        HorizontalScrollView suggestionsScroll =
                new HorizontalScrollView(this);

        suggestionsScroll.setHorizontalScrollBarEnabled(false);

        LinearLayout suggestions = new LinearLayout(this);
        suggestions.setOrientation(LinearLayout.HORIZONTAL);

        String[] suggestionsText = {
                "Explain a concept",
                "Give coding practice",
                "Interview questions"
        };

        for (String suggestion : suggestionsText) {

            TextView chip = label(
                    suggestion,
                    12,
                    textColor,
                    false
            );

            chip.setPadding(
                    dp(14), dp(9), dp(14), dp(9)
            );

            chip.setBackground(
                    borderBg(surfaceColor, dividerColor, 25)
            );

            LinearLayout.LayoutParams chipLp =
                    new LinearLayout.LayoutParams(-2, -2);

            chipLp.rightMargin = dp(8);
            suggestions.addView(chip, chipLp);

            chip.setOnClickListener(v -> {
                questionInput.setText(suggestion);
                questionInput.setSelection(questionInput.length());
                questionInput.requestFocus();
            });
        }

        suggestionsScroll.addView(suggestions);

        mainLayout.addView(
                suggestionsScroll,
                new LinearLayout.LayoutParams(-1, dp(42))
        );

        // Attachment status line.

        attachmentInfoText = label(
                "",
                12,
                secondaryColor,
                false
        );

        attachmentInfoText.setPadding(
                dp(10), dp(5), dp(10), dp(5)
        );

        attachmentInfoText.setVisibility(View.GONE);
        attachmentInfoText.setOnClickListener(
                v -> showAttachmentDetails()
        );

        attachmentInfoText.setOnLongClickListener(v -> {
            clearPendingAttachment();
            return true;
        });

        mainLayout.addView(
                attachmentInfoText,
                new LinearLayout.LayoutParams(-1, -2)
        );

        LinearLayout inputContainer =
                new LinearLayout(this);

        inputContainer.setOrientation(
                LinearLayout.HORIZONTAL
        );

        inputContainer.setGravity(
                Gravity.CENTER_VERTICAL
        );

        inputContainer.setPadding(
                dp(10), dp(8), dp(10), dp(8)
        );

        inputContainer.setBackground(
                borderBg(surfaceColor, dividerColor, 35)
        );

        inputContainer.setElevation(dp(5));

        LinearLayout.LayoutParams inputContainerLp =
                new LinearLayout.LayoutParams(-1, dp(72));

        inputContainerLp.topMargin = dp(6);
        mainLayout.addView(inputContainer, inputContainerLp);

        // Microphone button using your uploaded icon.

        ImageView microphoneButton = createImageIcon(
                STUDY_MIC_BASE64,
                9,
                "Speak your question"
        );

        microphoneButton.setBackground(
                bg(softAccentColor, 50)
        );

        inputContainer.addView(
                microphoneButton,
                new LinearLayout.LayoutParams(dp(48), dp(48))
        );

        microphoneButton.setOnClickListener(
                v -> startVoiceInput()
        );

        View separator = new View(this);
        separator.setBackgroundColor(dividerColor);

        inputContainer.addView(
                separator,
                new LinearLayout.LayoutParams(dp(1), dp(40))
        );

        questionInput = new EditText(this);
        questionInput.setHint("Ask anything...");
        questionInput.setTextColor(textColor);
        questionInput.setHintTextColor(secondaryColor);
        questionInput.setTextSize(15);
        questionInput.setSingleLine(false);
        questionInput.setMaxLines(4);
        questionInput.setGravity(Gravity.CENTER_VERTICAL);
        questionInput.setPadding(
                dp(12), dp(8), dp(8), dp(8)
        );
        questionInput.setBackgroundColor(Color.TRANSPARENT);

        inputContainer.addView(
                questionInput,
                new LinearLayout.LayoutParams(0, -1, 1)
        );

        // Attachment button using your uploaded link icon.

        ImageView attachmentButton = createImageIcon(
                STUDY_LINK_BASE64,
                6,
                "Attach a file"
        );

        inputContainer.addView(
                attachmentButton,
                new LinearLayout.LayoutParams(dp(38), dp(48))
        );

        attachmentButton.setOnClickListener(
                v -> openAttachmentPicker()
        );

        // Camera button using your uploaded camera icon.

        ImageView cameraButton = createImageIcon(
                STUDY_CAMERA_BASE64,
                6,
                "Take a photo"
        );

        inputContainer.addView(
                cameraButton,
                new LinearLayout.LayoutParams(dp(38), dp(48))
        );

        cameraButton.setOnClickListener(
                v -> openCamera()
        );

        sendButton = new Button(this);
        sendButton.setText("➤");
        sendButton.setTextSize(22);
        sendButton.setTextColor(Color.WHITE);
        sendButton.setAllCaps(false);
        sendButton.setPadding(0, 0, 0, 0);
        sendButton.setBackground(bg(accentColor, 50));

        inputContainer.addView(
                sendButton,
                new LinearLayout.LayoutParams(dp(52), dp(52))
        );

        sendButton.setOnClickListener(
                v -> sendQuestion()
        );

        questionInput.setOnEditorActionListener(
                (v, actionId, event) -> {
                    sendQuestion();
                    return true;
                }
        );

        questionInput.setOnFocusChangeListener(
                (v, hasFocus) -> {
                    if (hasFocus) {
                        chatScroll.post(() ->
                                chatScroll.fullScroll(View.FOCUS_DOWN)
                        );
                    }
                }
        );

        updateSendButton();
    }

    private void buildDrawer() {

        drawer = new LinearLayout(this);
        drawer.setOrientation(LinearLayout.VERTICAL);
        drawer.setPadding(
                dp(14), dp(16), dp(14), dp(12)
        );

        drawer.setBackground(
                borderBg(surfaceColor, dividerColor, 28)
        );

        drawer.setElevation(dp(15));

        TextView logo = centerLabel(
                "🎓",
                42,
                accentColor,
                false
        );

        drawer.addView(
                logo,
                new LinearLayout.LayoutParams(-1, dp(55))
        );

        TextView drawerTitle = centerLabel(
                "StudyLock AI",
                23,
                textColor,
                true
        );

        drawer.addView(drawerTitle);

        TextView subtitle = centerLabel(
                "Learn • Practice • Excel",
                13,
                secondaryColor,
                false
        );

        LinearLayout.LayoutParams subtitleLp =
                new LinearLayout.LayoutParams(-1, -2);

        subtitleLp.topMargin = dp(4);
        subtitleLp.bottomMargin = dp(18);
        drawer.addView(subtitle, subtitleLp);

        LinearLayout recentHeader =
                new LinearLayout(this);

        recentHeader.setOrientation(LinearLayout.HORIZONTAL);
        recentHeader.setGravity(Gravity.CENTER_VERTICAL);
        recentHeader.setPadding(
                dp(12), dp(10), dp(12), dp(10)
        );
        recentHeader.setBackground(bg(softAccentColor, 18));

        TextView recentIcon = label(
                "◷", 25, accentColor, true
        );

        recentHeader.addView(recentIcon);

        TextView recentTitle = label(
                "Recent Chats", 15, accentColor, true
        );

        LinearLayout.LayoutParams recentTitleLp =
                new LinearLayout.LayoutParams(0, -2, 1);

        recentTitleLp.leftMargin = dp(12);
        recentHeader.addView(recentTitle, recentTitleLp);

        TextView arrow = label(
                "›", 30, accentColor, true
        );

        recentHeader.addView(arrow);

        drawer.addView(
                recentHeader,
                new LinearLayout.LayoutParams(-1, dp(48))
        );

        recentHeader.setOnClickListener(v -> {
            closeDrawer();
            showHistory();
        });

        addRecentChats();
        addDrawerDivider();

        addDrawerItem("◉", "Choose Subject", this::chooseSubject);
        addDrawerItem("Aa", "Answer Mode", this::chooseMode);
        addDrawerItem("▤", "Theory Library", this::openLibrary);
        addDrawerItem("</>", "Code Debugger", this::openDebugger);
        addDrawerItem("♙", "Mock Interview", this::startMock);
        addDrawerItem("▥", "Progress", this::showProgress);
        addDrawerItem("☆", "Saved Answers", this::showBookmarks);
        addDrawerItem("◷", "Chat History", this::showHistory);
        addDrawerItem("↓", "Import Model", this::importModel);

        addDrawerDivider();

        addDrawerItem("⚙", "Settings", this::showProfileOptions);
        addDrawerItem("ⓘ", "About", this::showAbout);

        addDrawerDivider();

        addDrawerItem(
                "◐",
                "Dark Mode / Appearance",
                this::showProfileOptions
        );

        addDrawerItem(
                "↪",
                "Close Menu",
                this::closeDrawer
        );
    }

    private void chooseSubject() {

        String[] subjects = {
                "Java", "SQL", "Python"
        };

        new AlertDialog.Builder(this)
                .setTitle("Choose learning subject")
                .setItems(subjects, (dialog, which) ->
                        changeSubject(subjects[which])
                )
                .show();
    }

    private void addRecentChats() {

        JSONArray history = store.history();
        int added = 0;

        for (int i = history.length() - 1;
             i >= 0 && added < 3;
             i--) {

            JSONObject record = history.optJSONObject(i);

            if (record == null) continue;

            if (!record.optString("sender").equals("user")) {
                continue;
            }

            String message = record.optString("message");

            if (message.trim().isEmpty()) continue;

            String recentText = message;

            if (recentText.length() > 38) {
                recentText = recentText.substring(0, 35) + "...";
            }

            addRecentChatItem(recentText, message);
            added++;
        }

        if (added == 0) {
            TextView empty = label(
                    "No recent chats yet",
                    12,
                    secondaryColor,
                    false
            );

            empty.setPadding(
                    dp(12), dp(12), dp(12), dp(12)
            );

            drawer.addView(empty);
        }
    }

    private void addRecentChatItem(
            String title,
            String originalQuestion
    ) {

        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.HORIZONTAL);
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setPadding(
                dp(10), dp(9), dp(8), dp(9)
        );

        TextView icon = centerLabel(
                "▱", 22, accentColor, false
        );

        item.addView(
                icon,
                new LinearLayout.LayoutParams(dp(32), dp(40))
        );

        TextView name = label(
                title, 13, textColor, false
        );

        name.setMaxLines(2);

        LinearLayout.LayoutParams nameLp =
                new LinearLayout.LayoutParams(0, -2, 1);

        nameLp.leftMargin = dp(8);
        item.addView(name, nameLp);

        drawer.addView(
                item,
                new LinearLayout.LayoutParams(-1, -2)
        );

        item.setOnClickListener(v -> {
            closeDrawer();
            questionInput.setText(originalQuestion);
            questionInput.setSelection(questionInput.length());
            questionInput.requestFocus();
        });
    }

    private void addDrawerDivider() {

        View divider = new View(this);
        divider.setBackgroundColor(dividerColor);

        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(-1, dp(1));

        lp.setMargins(0, dp(8), 0, dp(8));
        drawer.addView(divider, lp);
    }

    private void addDrawerItem(
            String iconText,
            String title,
            Runnable action
    ) {

        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.HORIZONTAL);
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setPadding(
                dp(10), dp(8), dp(8), dp(8)
        );

        TextView icon = centerLabel(
                iconText,
                21,
                title.equals("Close Menu")
                        ? Color.RED
                        : accentColor,
                true
        );

        item.addView(
                icon,
                new LinearLayout.LayoutParams(dp(36), dp(38))
        );

        TextView name = label(
                title,
                14,
                title.equals("Close Menu")
                        ? Color.RED
                        : textColor,
                false
        );

        LinearLayout.LayoutParams nameLp =
                new LinearLayout.LayoutParams(0, -2, 1);

        nameLp.leftMargin = dp(10);
        item.addView(name, nameLp);

        drawer.addView(
                item,
                new LinearLayout.LayoutParams(-1, dp(43))
        );

        item.setOnClickListener(v -> {
            closeDrawer();
            action.run();
        });
    }

    private void toggleDrawer() {
        if (drawerOpen) {
            closeDrawer();
        } else {
            openDrawer();
        }
    }

    private void openDrawer() {

        drawerOpen = true;
        drawer.setVisibility(View.VISIBLE);
        drawer.setTranslationX(-dp(285));

        drawer.animate()
                .translationX(0)
                .setDuration(220)
                .start();
    }

    private void closeDrawer() {

        if (!drawerOpen) return;

        drawerOpen = false;

        drawer.animate()
                .translationX(-dp(285))
                .setDuration(180)
                .withEndAction(() ->
                        drawer.setVisibility(View.GONE)
                )
                .start();
    }

    @Override
    public void onBackPressed() {

        if (drawerOpen) {
            closeDrawer();
            return;
        }

        super.onBackPressed();
    }

    private void addBubble(
            String content,
            boolean user,
            boolean persist
    ) {

        TextView bubble = label(
                content,
                15,
                user ? Color.WHITE : textColor,
                false
        );

        bubble.setTextIsSelectable(true);
        bubble.setPadding(
                dp(14), dp(12), dp(14), dp(12)
        );

        bubble.setBackground(
                bg(user ? accentColor : surfaceColor, 18)
        );

        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(-2, -2);

        lp.setMargins(
                user ? dp(35) : 0,
                dp(5),
                user ? 0 : dp(25),
                dp(10)
        );

        lp.gravity = user
                ? Gravity.END
                : Gravity.START;

        messages.addView(bubble, lp);

        if (persist) {
            store.saveMessage(
                    subject,
                    user ? "user" : "assistant",
                    content,
                    mode
            );
        }

        chatScroll.post(() ->
                chatScroll.fullScroll(View.FOCUS_DOWN)
        );
    }

    private void showTutorAnswer(
            String answer,
            boolean aiGenerated
    ) {

        String displayed = aiGenerated
                ? "STUDYLOCK AI\n\n" + answer
                : "REVIEWED OFFLINE THEORY\n\n" + answer;

        lastAnswer = displayed;
        addBubble(displayed, false, true);
    }

    private void restoreHistory() {

        JSONArray history = store.history();

        int start = Math.max(
                0,
                history.length() - 30
        );

        for (int i = start; i < history.length(); i++) {

            JSONObject record =
                    history.optJSONObject(i);

            if (record == null) continue;

            String sender = record.optString("sender");
            String message = record.optString("message");

            addBubble(
                    message,
                    sender.equals("user"),
                    false
            );

            if (sender.equals("assistant")) {
                lastAnswer = message;
            }
        }
    }

    // =====================================================
    // PROFILE AND APP-WIDE THEME
    // =====================================================

    private void showProfileOptions() {

        String[] options = {
                "System Default",
                "Light Mode",
                "Dark Mode",
                "About StudyLock"
        };

        int saved = getSharedPreferences(
                "study_ui", MODE_PRIVATE
        ).getInt(
                "theme_mode",
                AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        );

        int selected = saved == AppCompatDelegate.MODE_NIGHT_NO ? 1
                : saved == AppCompatDelegate.MODE_NIGHT_YES ? 2
                  : 0;

        new AlertDialog.Builder(this)
                .setTitle("Appearance")
                .setSingleChoiceItems(
                        options,
                        selected,
                        (dialog, which) -> {

                            if (which == 3) {
                                dialog.dismiss();
                                showAbout();
                                return;
                            }

                            int newMode = which == 1
                                    ? AppCompatDelegate.MODE_NIGHT_NO
                                    : which == 2
                                      ? AppCompatDelegate.MODE_NIGHT_YES
                                      : AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;

                            getSharedPreferences("study_ui", MODE_PRIVATE)
                                    .edit()
                                    .putInt("theme_mode", newMode)
                                    .apply();

                            dialog.dismiss();

                            AppCompatDelegate.setDefaultNightMode(newMode);
                        }
                )
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAbout() {

        new AlertDialog.Builder(this)
                .setTitle("About StudyLock AI")
                .setMessage(
                        "StudyLock AI helps you learn Java, SQL and Python. " +
                                "Use the Theory Library, Code Debugger and " +
                                "Mock Interview to prepare for technical interviews."
                )
                .setPositiveButton("OK", null)
                .show();
    }

    private void chooseMode() {

        String[] choices = {
                "Comprehensive",
                "Interview",
                "Deep Dive",
                "Code Analysis"
        };

        new AlertDialog.Builder(this)
                .setTitle("Choose answer mode")
                .setItems(choices, (dialog, which) -> {

                    mode = choices[which];

                    statusText.setText(
                            "Answer mode: " + mode
                    );

                    addBubble(
                            "Answer mode changed to " + mode,
                            false,
                            false
                    );
                })
                .show();
    }

    private void changeSubject(String next) {

        if (busy) {
            Toast.makeText(
                    this,
                    "Finish the current answer first",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        subject = next;
        currentMockQuestion = null;
        mockIndex = 0;

        refreshSubjectButtons();

        addBubble(
                "Subject changed to " + subject,
                false,
                false
        );

        if (modelReady) {
            modelReady = false;

            statusText.setText(
                    "Switching subject..."
            );

            updateSendButton();

            engine.setSubject(subject);
        }
    }

    private void refreshSubjectButtons() {

        if (javaButton == null) return;

        Button[] buttons = {
                javaButton,
                sqlButton,
                pythonButton
        };

        String[] names = {
                "Java",
                "SQL",
                "Python"
        };

        for (int i = 0; i < buttons.length; i++) {

            boolean selected =
                    subject.equals(names[i]);

            buttons[i].setBackgroundTintList(null);

            buttons[i].setBackground(
                    bg(
                            selected
                                    ? surfaceColor
                                    : softAccentColor,
                            12
                    )
            );

            buttons[i].setTextColor(accentColor);

            buttons[i].setTypeface(
                    null,
                    selected
                            ? Typeface.BOLD
                            : Typeface.NORMAL
            );
        }
    }

    private void updateSendButton() {

        if (sendButton == null) return;

        boolean enabled = !busy && !attachmentLoading;

        sendButton.setEnabled(enabled);

        sendButton.setAlpha(
                enabled ? 1f : 0.5f
        );
    }

    private String professionalPrompt(String question) {

        String prefix =
                "You are a professional " + subject +
                        " technical trainer. " +
                        "For SQL use Oracle SQL by default. " +
                        "Be technically precise and do not invent facts. " +
                        "If uncertain, say so.\n\n";

        switch (mode) {

            case "Interview":
                prefix +=
                        "Provide a polished, technically accurate " +
                                "interview answer, important terminology, " +
                                "key rules, examples, and likely follow-ups.\n\n";
                break;

            case "Deep Dive":
                prefix +=
                        "Explain internal mechanisms, advanced rules, " +
                                "limitations, edge cases, architecture and " +
                                "performance where relevant.\n\n";
                break;

            case "Code Analysis":
                prefix +=
                        "Analyze the code carefully. Identify errors, " +
                                "explain execution, give corrected code, " +
                                "dry-run important steps, and analyze " +
                                "time and space complexity where relevant. " +
                                "Distinguish predicted behavior from " +
                                "actually executed results.\n\n";
                break;

            default:
                prefix +=
                        "Give a comprehensive professional answer: " +
                                "definition, full explanation, technical " +
                                "rules, useful code, execution flow, " +
                                "edge cases, practical use and interview points.\n\n";
        }

        return prefix +
                "Question:\n" +
                question;
    }

    private void sendQuestion() {

        if (busy) return;

        if (attachmentLoading) {
            Toast.makeText(
                    this,
                    "Please wait while the attached text file is being read.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        String question = questionInput
                .getText()
                .toString()
                .trim();

        if (question.isEmpty() && pendingAttachmentName == null) {
            questionInput.setError(
                    "Enter a question or attach a file"
            );
            return;
        }

        if (question.isEmpty()) {
            question = pendingImageAttachment
                    ? "Please help me with the attached photo."
                    : "Please review the attached file.";
        }

        String promptQuestion = question;
        String visibleQuestion = question;

        if (pendingAttachmentName != null) {

            visibleQuestion += "\n\n[Attached: " +
                    pendingAttachmentName + "]";

            promptQuestion += "\n\nAttached file: " +
                    pendingAttachmentName + ".\n";

            if (pendingAttachmentText != null &&
                    !pendingAttachmentText.trim().isEmpty()) {

                promptQuestion +=
                        "The following text was read from the attached file. " +
                                "Use it as source material for your answer:\n\n" +
                                pendingAttachmentText;

                visibleQuestion +=
                        "\n[Text content included for analysis]";

            } else if (pendingImageAttachment) {

                promptQuestion +=
                        "The user attached an image. The current OfflineTutorEngine " +
                                "accepts text only and cannot inspect image pixels. Do not " +
                                "pretend to have seen the image. Ask the user to describe it " +
                                "or type the relevant text.";

                visibleQuestion +=
                        "\n[Image attached; visual analysis is not supported by this text-only model]";

            } else {

                promptQuestion +=
                        "The attached file type could not be converted to text by " +
                                "this screen. Do not pretend to have read it. Ask the user " +
                                "to paste its text or choose a supported text file.";

                visibleQuestion +=
                        "\n[File name attached; file contents not readable here]";
            }
        }

        questionInput.setText("");
        hideWelcome();

        addBubble(visibleQuestion, true, true);
        clearPendingAttachment();

        if (currentMockQuestion != null) {
            evaluateMock(question);
            return;
        }

        String reviewed =
                TutorKnowledge.find(subject, question);

        boolean specificTheoryRequest =
                question.toLowerCase(Locale.ROOT)
                        .matches(
                                ".*(what is|explain|define|" +
                                        "difference between|describe).*"
                        );

        boolean codeQuestion =
                question.contains("{") ||
                        question.contains(";") ||
                        question.contains("```") ||
                        question.contains("Traceback") ||
                        question.toLowerCase(Locale.ROOT)
                                .contains("error");

        if (reviewed != null &&
                specificTheoryRequest &&
                !codeQuestion &&
                !mode.equals("Deep Dive") &&
                !mode.equals("Code Analysis") &&
                promptQuestion.equals(question)) {

            showTutorAnswer(reviewed, false);
            return;
        }

        if (!modelReady) {
            addBubble(
                    "A generative offline AI model is not ready.\n\n" +
                            "Open Theory Library to view reviewed answers, " +
                            "practice a mock interview, or import a compatible " +
                            "offline model.",
                    false,
                    false
            );
            return;
        }

        busy = true;
        updateSendButton();

        engine.ask(
                professionalPrompt(promptQuestion)
        );
    }

    private void openLibrary() {

        String[] topics =
                TutorKnowledge.topics(subject);

        new AlertDialog.Builder(this)
                .setTitle(subject + " Theory Library")
                .setItems(topics, (dialog, which) -> {

                    String topic = topics[which];

                    String answer =
                            TutorKnowledge.byTopic(
                                    subject,
                                    topic
                            );

                    if (answer != null) {
                        hideWelcome();

                        addBubble(
                                "Topic: " + topic,
                                true,
                                false
                        );

                        showTutorAnswer(answer, false);
                    }
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void openDebugger() {

        mode = "Code Analysis";

        addBubble(
                "CODE DEBUGGER\n\n" +
                        "Paste your Java, SQL or Python code " +
                        "and describe the expected result.\n\n" +
                        "When the offline AI model is ready, it can " +
                        "analyze potential errors and explain the logic.\n\n" +
                        "This feature does not execute code.",
                false,
                false
        );

        questionInput.setHint(
                "Paste Java, SQL or Python code..."
        );

        hideWelcome();
    }

    private int subjectIndex() {

        if (subject.equals("SQL")) return 1;
        if (subject.equals("Python")) return 2;

        return 0;
    }

    private void startMock() {

        if (busy) {
            Toast.makeText(
                    this,
                    "Finish the current reply",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        hideWelcome();

        mockIndex = 0;
        currentMockQuestion = null;

        askNextMock();
    }

    private void askNextMock() {

        int index = subjectIndex();

        if (mockIndex >= MOCK_QUESTIONS[index].length) {

            currentMockQuestion = null;

            addBubble(
                    "Mock interview completed!\n\n" +
                            "Open Progress to review your recorded scores.",
                    false,
                    false
            );

            return;
        }

        currentMockQuestion =
                MOCK_QUESTIONS[index][mockIndex];

        addBubble(
                "MOCK INTERVIEW • " + subject +
                        "\nQuestion " + (mockIndex + 1) +
                        " of " + MOCK_QUESTIONS[index].length +
                        "\n\n" + currentMockQuestion +
                        "\n\nType your answer and tap Send.",
                false,
                false
        );
    }

    private void evaluateMock(String answer) {

        int index = subjectIndex();

        String lower =
                answer.toLowerCase(Locale.ROOT);

        String[] expected =
                MOCK_KEYWORDS[index][mockIndex];

        int matched = 0;

        StringBuilder missing =
                new StringBuilder();

        for (String keyword : expected) {

            if (lower.contains(keyword)) {
                matched++;
            } else {
                missing.append("• ")
                        .append(keyword)
                        .append("\n");
            }
        }

        int score = (int) Math.round(
                matched * 10.0 / expected.length
        );

        store.saveMockResult(
                subject,
                currentMockQuestion,
                score
        );

        addBubble(
                "MOCK ANSWER REVIEW\n\n" +
                        "Keyword coverage score: " +
                        score + "/10\n\n" +
                        "Expected concepts matched: " +
                        matched + "/" + expected.length +
                        "\n\nMissing keywords:\n" +
                        (missing.length() == 0
                                ? "None from this basic rubric."
                                : missing.toString()) +
                        "\nThis is a basic keyword-coverage score, " +
                        "not a reliable assessment of technical correctness.",
                false,
                false
        );

        String reference = TutorKnowledge.find(
                subject,
                currentMockQuestion
        );

        if (reference != null) {
            addBubble(
                    "REFERENCE ANSWER\n\n" + reference,
                    false,
                    false
            );
        }

        mockIndex++;
        currentMockQuestion = null;

        new AlertDialog.Builder(this)
                .setTitle("Continue interview?")
                .setMessage(
                        "Your result was saved to Progress."
                )
                .setPositiveButton(
                        "Next question",
                        (d, w) -> askNextMock()
                )
                .setNegativeButton(
                        "Finish",
                        (d, w) -> addBubble(
                                "Mock interview stopped.",
                                false,
                                false
                        )
                )
                .show();
    }

    private void showProgress() {

        JSONArray results =
                store.mockResults();

        int total = results.length();
        int totalScore = 0;

        int javaCount = 0;
        int sqlCount = 0;
        int pythonCount = 0;

        StringBuilder recent =
                new StringBuilder();

        for (int i = 0; i < total; i++) {

            JSONObject item =
                    results.optJSONObject(i);

            if (item == null) continue;

            totalScore += item.optInt("score");

            String topic =
                    item.optString("subject");

            if (topic.equals("Java")) javaCount++;
            if (topic.equals("SQL")) sqlCount++;
            if (topic.equals("Python")) pythonCount++;
        }

        int start = Math.max(0, total - 5);

        for (int i = total - 1; i >= start; i--) {

            JSONObject item =
                    results.optJSONObject(i);

            if (item == null) continue;

            recent.append(item.optString("subject"))
                    .append(" • ")
                    .append(item.optInt("score"))
                    .append("/10\n")
                    .append(item.optString("question"))
                    .append("\n\n");
        }

        String average = total == 0
                ? "Not available"
                : String.format(
                Locale.US,
                "%.1f/10",
                totalScore / (double) total
        );

        new AlertDialog.Builder(this)
                .setTitle("Learning Progress")
                .setMessage(
                        "Mock questions answered: " + total +
                                "\nAverage keyword score: " + average +
                                "\n\nJava: " + javaCount +
                                "\nSQL: " + sqlCount +
                                "\nPython: " + pythonCount +
                                "\n\nRecent results:\n" +
                                (recent.length() == 0
                                        ? "No mock results yet"
                                        : recent.toString()) +
                                "\nScores use a basic keyword rubric."
                )
                .setPositiveButton("Close", null)
                .show();
    }

    private void showBookmarks() {

        JSONArray saved = store.bookmarks();

        if (saved.length() == 0) {
            new AlertDialog.Builder(this)
                    .setTitle("Saved Answers")
                    .setMessage(
                            "No bookmarked answers yet.\n\n" +
                                    "Long-press an answer to save it."
                    )
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        String[] items =
                new String[saved.length()];

        for (int i = 0; i < saved.length(); i++) {

            JSONObject entry =
                    saved.optJSONObject(i);

            String answer = entry == null
                    ? ""
                    : entry.optString("answer");

            items[i] = (entry == null
                    ? ""
                    : entry.optString("subject") + ": ") +
                    answer.substring(
                            0, Math.min(70, answer.length())
                    );
        }

        new AlertDialog.Builder(this)
                .setTitle("Saved Answers")
                .setItems(items, (dialog, which) -> {

                    JSONObject entry =
                            saved.optJSONObject(which);

                    if (entry != null) {
                        new AlertDialog.Builder(this)
                                .setTitle(
                                        entry.optString("subject")
                                )
                                .setMessage(
                                        entry.optString("answer")
                                )
                                .setPositiveButton("Close", null)
                                .show();
                    }
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void showHistory() {

        JSONArray history = store.history();

        StringBuilder content =
                new StringBuilder();

        int start = Math.max(
                0,
                history.length() - 30
        );

        for (int i = start; i < history.length(); i++) {

            JSONObject entry =
                    history.optJSONObject(i);

            if (entry == null) continue;

            content.append(
                    entry.optString("subject")
            );

            content.append(" • ");

            content.append(
                    entry.optString("sender")
            );

            content.append("\n");

            content.append(
                    entry.optString("message")
            );

            content.append("\n\n");
        }

        new AlertDialog.Builder(this)
                .setTitle("Chat History")
                .setMessage(
                        content.length() == 0
                                ? "No saved chat messages yet."
                                : content.toString()
                )
                .setPositiveButton("Close", null)
                .setNeutralButton(
                        "Clear history",
                        (d, w) -> confirmClearHistory()
                )
                .show();
    }

    private void confirmClearHistory() {

        new AlertDialog.Builder(this)
                .setTitle("Delete chat history?")
                .setMessage(
                        "This clears stored chat history. " +
                                "Bookmarked answers and progress remain."
                )
                .setPositiveButton(
                        "Delete",
                        (d, w) -> {

                            if (store.clearHistory()) {

                                messages.removeAllViews();
                                lastAnswer = "";

                                messages.addView(
                                        welcomeLayout,
                                        new LinearLayout.LayoutParams(-1, -1)
                                );

                                showWelcome();

                                Toast.makeText(
                                        this,
                                        "History cleared",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        }
                )
                .setNegativeButton("Cancel", null)
                .show();
    }

    // =====================================================
    // VOICE INPUT
    // =====================================================

    private void startVoiceInput() {

        Intent intent = new Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH
        );

        intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        );

        intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                Locale.getDefault().toString()
        );

        intent.putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "Speak your question for StudyLock AI"
        );

        intent.putExtra(
                RecognizerIntent.EXTRA_MAX_RESULTS,
                1
        );

        try {
            startActivityForResult(intent, VOICE_INPUT);

        } catch (ActivityNotFoundException error) {
            Toast.makeText(
                    this,
                    "No speech recognition app is available on this device.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // =====================================================
    // FILE ATTACHMENT
    // =====================================================

    private void openAttachmentPicker() {

        Intent intent = new Intent(
                Intent.ACTION_OPEN_DOCUMENT
        );

        intent.addCategory(
                Intent.CATEGORY_OPENABLE
        );

        intent.setType("*/*");

        intent.addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION
        );

        try {
            startActivityForResult(intent, PICK_ATTACHMENT);

        } catch (ActivityNotFoundException error) {
            Toast.makeText(
                    this,
                    "No file picker is available on this device.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private String getDisplayName(Uri uri) {

        Cursor cursor = null;

        try {
            cursor = getContentResolver().query(
                    uri,
                    new String[]{
                            android.provider.OpenableColumns.DISPLAY_NAME
                    },
                    null,
                    null,
                    null
            );

            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(
                        android.provider.OpenableColumns.DISPLAY_NAME
                );

                if (index >= 0) {
                    return cursor.getString(index);
                }
            }

        } catch (Exception ignored) {

        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return "attached_file";
    }

    private boolean isSupportedTextFile(
            String name,
            String mime
    ) {

        if (mime != null && (
                mime.startsWith("text/") ||
                        mime.equals("application/json") ||
                        mime.equals("application/xml") ||
                        mime.equals("application/javascript")
        )) {
            return true;
        }

        String lower = name == null
                ? ""
                : name.toLowerCase(Locale.ROOT);

        return lower.endsWith(".txt") ||
                lower.endsWith(".md") ||
                lower.endsWith(".java") ||
                lower.endsWith(".sql") ||
                lower.endsWith(".py") ||
                lower.endsWith(".csv") ||
                lower.endsWith(".json") ||
                lower.endsWith(".xml") ||
                lower.endsWith(".html") ||
                lower.endsWith(".css") ||
                lower.endsWith(".js") ||
                lower.endsWith(".log");
    }

    private String readTextAttachment(Uri uri) throws IOException {

        final int maxBytes = 32 * 1024;

        try (
                InputStream input =
                        getContentResolver().openInputStream(uri);

                ByteArrayOutputStream output =
                        new ByteArrayOutputStream()
        ) {

            if (input == null) {
                throw new IOException(
                        "Unable to open this file."
                );
            }

            byte[] buffer = new byte[8192];

            int count;
            int total = 0;
            boolean truncated = false;

            while ((count = input.read(buffer)) != -1) {

                int remaining = maxBytes - total;

                if (remaining <= 0) {
                    truncated = true;
                    break;
                }

                int writeCount = Math.min(count, remaining);

                output.write(buffer, 0, writeCount);
                total += writeCount;

                if (writeCount < count) {
                    truncated = true;
                    break;
                }
            }

            String text = output.toString("UTF-8");

            if (truncated) {
                text += "\n\n[File text truncated after 32 KB.]";
            }

            return text;
        }
    }

    private void handlePickedAttachment(Uri uri) {

        if (uri == null) return;

        pendingAttachmentName = getDisplayName(uri);
        pendingAttachmentMime = getContentResolver().getType(uri);
        pendingAttachmentText = null;
        pendingCameraBitmap = null;

        pendingImageAttachment =
                pendingAttachmentMime != null &&
                        pendingAttachmentMime.startsWith("image/");

        final String name = pendingAttachmentName;
        final String mime = pendingAttachmentMime;

        if (isSupportedTextFile(name, mime)) {

            attachmentLoading = true;
            updateSendButton();

            attachmentInfoText.setText(
                    "Reading " + name + "..."
            );

            attachmentInfoText.setVisibility(View.VISIBLE);

            importExecutor.execute(() -> {

                String loadedText = null;
                String failure = null;

                try {
                    loadedText = readTextAttachment(uri);

                } catch (Exception error) {
                    failure = error.getMessage();
                }

                final String textResult = loadedText;
                final String errorResult = failure;

                runOnUiThread(() -> {

                    if (isFinishing() || isDestroyed()) return;

                    if (!name.equals(pendingAttachmentName)) return;

                    attachmentLoading = false;

                    if (errorResult == null) {

                        pendingAttachmentText = textResult;

                        attachmentInfoText.setText(
                                "📎 " + name + " attached • tap to remove"
                        );

                        Toast.makeText(
                                this,
                                "Text file attached and ready to include.",
                                Toast.LENGTH_SHORT
                        ).show();

                    } else {

                        pendingAttachmentText = null;

                        attachmentInfoText.setText(
                                "📎 " + name + " attached • tap to remove"
                        );

                        Toast.makeText(
                                this,
                                "Could not read file text: " + errorResult,
                                Toast.LENGTH_LONG
                        ).show();
                    }

                    updateSendButton();
                });
            });

        } else {

            updateAttachmentStatus();

            if (pendingImageAttachment) {

                Toast.makeText(
                        this,
                        "Image selected. The current offline AI model is text-only and cannot inspect image pixels.",
                        Toast.LENGTH_LONG
                ).show();

            } else {

                Toast.makeText(
                        this,
                        "File selected. Only text and code files can be read by this screen.",
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }

    // =====================================================
    // CAMERA
    // =====================================================

    private void openCamera() {

        Intent intent = new Intent(
                MediaStore.ACTION_IMAGE_CAPTURE
        );

        try {
            // Launch the system camera app.
            // The external camera returns a preview bitmap.
            startActivityForResult(intent, CAPTURE_PHOTO);

        } catch (ActivityNotFoundException error) {

            Toast.makeText(
                    this,
                    "Unable to open the camera.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void updateAttachmentStatus() {

        if (attachmentInfoText == null) return;

        if (pendingAttachmentName == null) {
            attachmentInfoText.setVisibility(View.GONE);
            attachmentInfoText.setText("");
            return;
        }

        String label = pendingImageAttachment
                ? "📷 " + pendingAttachmentName + " attached"
                : "📎 " + pendingAttachmentName + " attached";

        attachmentInfoText.setText(
                label + " • tap to remove"
        );

        attachmentInfoText.setTextColor(accentColor);
        attachmentInfoText.setVisibility(View.VISIBLE);
    }

    private void showAttachmentDetails() {

        if (pendingAttachmentName == null) return;

        if (pendingCameraBitmap != null) {

            ImageView preview = new ImageView(this);
            preview.setImageBitmap(pendingCameraBitmap);
            preview.setAdjustViewBounds(true);
            preview.setScaleType(
                    ImageView.ScaleType.FIT_CENTER
            );
            preview.setMaxHeight(dp(360));

            new AlertDialog.Builder(this)
                    .setTitle("Captured photo preview")
                    .setView(preview)
                    .setPositiveButton("Keep photo", null)
                    .setNegativeButton(
                            "Remove",
                            (dialog, which) -> clearPendingAttachment()
                    )
                    .show();

        } else {

            new AlertDialog.Builder(this)
                    .setTitle("Attachment")
                    .setMessage(
                            pendingAttachmentName + "\n\n" +
                                    (pendingAttachmentText != null
                                            ? "Text content is ready to include with your question."
                                            : pendingImageAttachment
                                              ? "This offline AI model cannot view image content."
                                              : "This file type is attached by name, but its contents are not readable here.") +
                                    "\n\nLong-press the attachment label to remove it."
                    )
                    .setPositiveButton("OK", null)
                    .setNegativeButton(
                            "Remove",
                            (dialog, which) -> clearPendingAttachment()
                    )
                    .show();
        }
    }

    private void clearPendingAttachment() {

        pendingAttachmentName = null;
        pendingAttachmentText = null;
        pendingAttachmentMime = null;
        pendingCameraBitmap = null;
        pendingImageAttachment = false;
        attachmentLoading = false;

        updateAttachmentStatus();
        updateSendButton();
    }

    // =====================================================
    // IMPORT OFFLINE AI MODEL
    // =====================================================

    private void importModel() {

        if (busy) {
            Toast.makeText(
                    this,
                    "Finish the current answer first",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        Intent intent = new Intent(
                Intent.ACTION_OPEN_DOCUMENT
        );

        intent.addCategory(
                Intent.CATEGORY_OPENABLE
        );

        intent.setType("*/*");

        startActivityForResult(
                intent,
                PICK_MODEL
        );
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data
    ) {

        super.onActivityResult(
                requestCode,
                resultCode,
                data
        );

        // Speech recognition result.

        if (requestCode == VOICE_INPUT) {

            if (resultCode == RESULT_OK && data != null) {

                ArrayList<String> results =
                        data.getStringArrayListExtra(
                                RecognizerIntent.EXTRA_RESULTS
                        );

                if (results != null && !results.isEmpty()) {

                    String spokenText = results.get(0);

                    String existing = questionInput
                            .getText()
                            .toString()
                            .trim();

                    String combined = existing.isEmpty()
                            ? spokenText
                            : existing + " " + spokenText;

                    questionInput.setText(combined);

                    questionInput.setSelection(
                            questionInput.length()
                    );

                    questionInput.requestFocus();
                }
            }

            return;
        }

        // File picker result.

        if (requestCode == PICK_ATTACHMENT) {

            if (resultCode == RESULT_OK &&
                    data != null &&
                    data.getData() != null) {

                handlePickedAttachment(data.getData());
            }

            return;
        }

        // Camera result.

        if (requestCode == CAPTURE_PHOTO) {

            if (resultCode == RESULT_OK &&
                    data != null &&
                    data.getExtras() != null) {

                Object captured =
                        data.getExtras().get("data");

                if (captured instanceof Bitmap) {

                    pendingCameraBitmap = (Bitmap) captured;
                    pendingAttachmentName = "Camera photo";
                    pendingAttachmentMime = "image/jpeg";
                    pendingAttachmentText = null;
                    pendingImageAttachment = true;

                    updateAttachmentStatus();

                    Toast.makeText(
                            this,
                            "Photo captured. Tap its attachment label to preview it.",
                            Toast.LENGTH_LONG
                    ).show();

                } else {

                    Toast.makeText(
                            this,
                            "The camera did not return a photo preview.",
                            Toast.LENGTH_LONG
                    ).show();
                }
            }

            return;
        }

        // Imported AI model result.

        if (requestCode != PICK_MODEL ||
                resultCode != RESULT_OK ||
                data == null ||
                data.getData() == null) {
            return;
        }

        Uri uri = data.getData();

        busy = true;
        modelReady = false;

        statusText.setText(
                "Importing offline model..."
        );

        updateSendButton();

        importExecutor.execute(() -> {

            File temp = new File(
                    getFilesDir(),
                    "model_import.tmp"
            );

            File destination = new File(
                    getFilesDir(),
                    "model.litertlm"
            );

            try (
                    InputStream input =
                            getContentResolver()
                                    .openInputStream(uri);

                    FileOutputStream output =
                            new FileOutputStream(temp)
            ) {

                if (input == null) {
                    throw new Exception(
                            "Cannot open selected model file."
                    );
                }

                byte[] buffer = new byte[65536];
                int count;

                while ((count = input.read(buffer)) != -1) {
                    output.write(buffer, 0, count);
                }

                output.flush();

                if (temp.length() <
                        100L * 1024L * 1024L) {

                    throw new Exception(
                            "File appears too small. " +
                                    "Select a compatible .litertlm model."
                    );
                }

                if (destination.exists() &&
                        !destination.delete()) {

                    throw new Exception(
                            "Unable to replace the previous model."
                    );
                }

                if (!temp.renameTo(destination)) {

                    throw new Exception(
                            "Unable to install selected model."
                    );
                }

                runOnUiThread(() -> {

                    busy = false;

                    statusText.setText(
                            "Initializing AI model..."
                    );

                    engine.loadModel(
                            destination.getAbsolutePath()
                    );
                });

            } catch (Exception error) {

                temp.delete();

                runOnUiThread(() -> {

                    busy = false;

                    statusText.setText(
                            "Model import failed"
                    );

                    addBubble(
                            error.getMessage() == null
                                    ? "Unknown import error"
                                    : error.getMessage(),
                            false,
                            false
                    );

                    updateSendButton();
                });
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        int savedTheme = getSharedPreferences(
                "study_ui", MODE_PRIVATE
        ).getInt(
                "theme_mode",
                AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        );

        if (savedTheme != AppCompatDelegate.getDefaultNightMode()) {
            AppCompatDelegate.setDefaultNightMode(savedTheme);
        }
    }

    @Override
    protected void onDestroy() {

        super.onDestroy();

        if (engine != null) {
            engine.close();
        }

        importExecutor.shutdown();
    }
}