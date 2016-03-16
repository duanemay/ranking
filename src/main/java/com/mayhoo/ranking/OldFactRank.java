package com.mayhoo.ranking; /**
 * Translated by Duane May from code by DAVID ROTHMAN, 11/9/90
 * MAXIMUM LIKELIHOOD ESTIMATES OF LOGITS
 *
 * @link http://homepages.cae.wisc.edu/~dwilson/rsfc/rate/rothman.html
 */

import com.mayhoo.model.Game;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;

import java.io.IOException;
import java.util.List;

public class OldFactRank implements RankingAlgorithm
{
    private int numberIterations = 99;
    private League league;

    public OldFactRank(League league)
    {
        this.league = league;
    }

    //    0040 DEFINT I-N,S,P,W
    //    0050 DEFDBL A-H,O,Q,R,T-V,X-Z
    //    0060 DIM N(685,20),AVE(685),XZ(685,3),GR(2),IJ(2),YY(2)

    //        0070 OPEN "I",#5, "XDIV.DB"
    //        0080 OPEN "I",#4, "GUESS.DB"
    //        0085 OPEN "I",#3, "SCORE.DB"
    //        0110 OPEN "O",#8, "ITERATE.DB"

    //        0120 DLIM = .5D0
    //        0130 FOR I=1 TO 64
    //        0140 IF 1D0+DLIM = 1D0 GOTO 0170
    //        0150 DLIM = DLIM/2D0
    //        0160 NEXT I
    //    0170 DLIM = DLIM*8D0

    @Override
    public String getName()
    {
        return "FOUNDATION FOR THE ANALYSIS OF COMPETITIONS AND TOURNAMENTS";
    }

    @Override
    public void setNumberIterations(int numberIterations)
    {
        this.numberIterations = numberIterations;
    }

    @Override
    public void calc() throws IOException
    {
        List<Game> games = league.getGames();
        List<Team> teams = league.getTeams();
        teams.sort(Team.byId);

        int numGames = games.size();
        int numTeams = teams.size();

        int maxGamesAllowed = 20;
        double FAC = 1.813799364234218d / 15d;

        int mark = 0;
        double q = 0;
        double q1 = 0;
        double q2 = 0;
        double q3;
        double q4;
        boolean isa;
        double f;
        double r;
        double ra;
        double ral;
        String name;
        int mm;

        double xzm = 0d;
        double xx;
        double xu;
        double xz[][] = new double[numTeams][4];

        double ave[] = new double[numTeams];
        Integer opponentIndices[][] = new Integer[numTeams][maxGamesAllowed];
        int nn;
        int nn1 = 0;

        double limitOfDoubles = .5;
        for (int i = 0; i < 64; i++)
        {
            if (limitOfDoubles + 1d == 1d)
            {
                break;
            }
            limitOfDoubles = limitOfDoubles / 2d;
        }
        limitOfDoubles *= 8d;

        for (int i = 0; i < numTeams; i++)
        {
            Team team = teams.get(i);
            double guess = team.getLogit();
            xz[i][0] = guess;
            xzm += guess;
        }

        //        0510 TEAM = NTEAM
        //    0520 XZM = XZM/TEAM
        //    0522 FOR I=1 TO NTEAM
        //    0523 XZ(I,0) = EXP(FAC*(XZ(I,0)-XZM))
        //        0524 AVE(I) = 0D0
        //        0525 FOR J=1 TO NSKED
        //    0526 N(I,J) = 0
        //        0527 NEXT J
        //    0528 NEXT I
        xzm = xzm / numTeams;
        for (int i = 0; i < numTeams; i++)
        {
            xz[i][0] = Math.exp(FAC * (xz[i][0] - xzm));
        }

        //    0530 FOR I=1 TO NGAME
        //    0550 I1 - FIRST ENTRY IS INDEX OF FIRST TEAM IN GAME
        //    0560 S1 -  SECOND ENTRY IS SCORE OF FIRST TEAM IN GAME
        //    0570 I2 - THIRD ENTRY IS INDEX OF SECOND TEAM IN GAME
        //    0580 S2 - FOURTH ENTRY IS SCORE OF SECOND TEAM IN GAME
        //    0640 DEL = S2-S1
        //    0650 REM GRADE THIS MARGIN
        //    0660 R = .25D0
        //        0670 IF DEL < 0D0 THEN R = .5D0 ELSE IF DEL > 0D0 THEN R = 0D0
        //        0690 GR(1) = R+.5D0/(1D0+EXP(FAC*DEL))
        //        0700 GR(2) = 1D0-GR(1)
        //    0720 IJ(1) = I1
        //    0730 IJ(2) = I2
        //    0740 FOR K=1 TO 2
        //        0750 IJK = IJ(K)
        //    0810 REM ACCUMULATE GRADES
        //    0820 AVE(IJK) = AVE(IJK)+GR(K)
        //    0830 REM COMPOSE INCIDENCE MATRIX
        //    0840 FOR J=1 TO NSKED
        //    0850 IF N(IJK,J) = 0 THEN GOTO 0890
        //        0860 NEXT J
        //    0865 GOSUB 2050
        //        0870 PRINT#8," TOO MANY GAMES AGAINST ",N$
        //    0880 STOP
        //    0890 N(IJK,J) = IJ(3-K)
        //    0900 NEXT K
        //    0910 NEXT I
        //    0915 CLOSE #3

        for (Game game : games)
        {
            int delta = game.getScore2() - game.getScore1();

            r = .25d;
            if (delta < 0)
            {
                r = .5d;
            } else if (delta > 0)
            {
                r = 0d;
            }
            double grade[] = new double[2];
            grade[0] = r + 0.5d / (1d + Math.exp(FAC * delta));
            grade[1] = 1 - grade[0];

            int ij[] = new int[2];  // teamIndices
            ij[0] = teams.indexOf(game.getTeam1());
            ij[1] = teams.indexOf(game.getTeam2());

            for (int k = 0; k < 2; k++)
            {
                int indexOfThisTeam = ij[k];
                ave[indexOfThisTeam] += grade[k];

                int j = 0;
                for (; j < maxGamesAllowed; j++)
                {
                    if (opponentIndices[indexOfThisTeam][j] == null)
                    {
                        break; // out of j loop
                    }

                    name = teams.get(indexOfThisTeam).getName();
                    // GOSUB 2050  ???
                    //    2045 REM FIND IJK-TH TEAM NAME
                    //    2050 OPEN "I",#2, "TEAM.DB"
                    //        2060 FOR KK=1 TO IJK
                    //    2070 INPUT#2,N$
                    //    2080 NEXT KK
                    //    2090 CLOSE #2
                    //        2100 RETURN
                }
                if (j > maxGamesAllowed)
                {
                    throw new RuntimeException("Too Many Games");
                }
                opponentIndices[indexOfThisTeam][j] = ij[1 - k];
            }
        }

        //        0920 REM ACCELERATED ONE-AT-A-TIME CONVERGENCE OF ESTIMATES
        //    0930 FOR II=1 TO NIT
        //    ISA = 1
        //    IF (II\9)*9 = II THEN ISA = 0
        //        0931 FOR NNN=-3 TO 2
        //        0932 NN = NNN
        //    0933 IF NN < 0 THEN NN = 0
        //    0936 NN1 = NN+1
        //        0937 IF NNN < 0 THEN NN1 = 0
        //    0940 MARK = 0
        boolean setNn1ToZero = true;
        iiLoop:
        for (int ii = 0; ii < numberIterations; ii++)
        {
            isa = true;
            if ((ii / 9) * 9 == ii)
            {
                isa = false;
            }

            for (int nnn = -3; nnn < 2; nnn++)
            {
                nn = nnn;
                if (nn < 0)
                {
                    nn = 0;
                }
                nn1 = nn + 1;
                if (nnn < 0)
                {
                    nn1 = 0;
                }
                mark = 0;

                //        0950 FOR I=1 TO NTEAM
                //    0955 XZ(I,NN1) = XZ(I,NN)
                //    0960 IF N(I,1) = 0 THEN GOTO 1070
                //        0965 MM = NN
                //    0966 IF N(I,1) < I THEN MM = NN1
                //    0970 F = 1D0/(XZ(I,NN)+XZ(N(I,1),MM))
                //        0980 FOR J=2 TO NSKED
                //    0990 IF N(I,J) = 0 THEN GOTO 1020
                //        0995 MM = NN
                //    0996 IF N(I,J) < I THEN MM = NN1
                //    1000 F = F+1D0/(XZ(I,NN)+XZ(N(I,J),MM))
                //        1010 NEXT J
                //    1020 XX = AVE(I)/F
                //    1030 XU = XX-XZ(I,NN)
                //    1040 IF XU = 0D0 THEN GOTO 1070
                //        1050 IF ABS(XU) > DLIM*XX THEN MARK = MARK+1
                //        1060 XZ(I,NN1) = XX
                //    1070 NEXT I
                for (int i = 0; i < numTeams; i++)
                {
                    xz[i][nn1] = xz[i][nn];
                    if (opponentIndices[i][0] == null)
                    {
                        continue; // next i
                    }
                    mm = nn;
                    if (opponentIndices[i][0] < i)
                    {
                        mm = nn1;
                    }
                    f = 1d / (xz[i][nn] + xz[opponentIndices[i][0]][mm]);
                    for (int j = 1; j < maxGamesAllowed; j++)
                    {
                        if (opponentIndices[i][j] == null)
                        {
                            break; // exit j loop
                        }
                        mm = nn;
                        if (opponentIndices[i][j] < i)
                        {
                            mm = nn1;
                        }
                        f += 1d / (xz[i][nn] + xz[opponentIndices[i][j]][mm]);
                    } // for: j
                    xx = ave[i] / f;
                    xu = xx - xz[i][nn];

                    if (xu != 0)
                    {
                        if (Math.abs(xu) > limitOfDoubles * xx)
                        {
                            mark++;
                        }
                        xz[i][nn1] = xx;
                    }
                } // for: i

                //    1074 IF MARK = 0 THEN GOTO 1110
                //        1076 NEXT NNN
                if (mark == 0)
                {
                    setNn1ToZero = false;
                    break iiLoop;
                }
            }

            //    Q1 = 0D0
            //    Q2 = 0D0
            //    FOR I=1 TO NTEAM
            //    XZ(I,0) = LOG(XZ(I,2)/XZ(I,1))
            //    XZ(I,1) = LOG(XZ(I,3)/XZ(I,2))
            //    Q1 = Q1+XZ(I,0)*XZ(I,1)
            //    Q2 = Q2+XZ(I,0)*XZ(I,0)
            //    NEXT I

            q1 = 0;
            q2 = 0;

            for (int i = 0; i < numTeams; i++)
            {
                xz[i][0] = Math.log(xz[i][2] / xz[i][1]);
                xz[i][1] = Math.log(xz[i][3] / xz[i][2]);
                q1 += xz[i][0] * xz[i][1];
                q2 += xz[i][0] * xz[i][0];
            }

            //    RA = Q1/Q2
            //        RAL = 1D0-.1D0/MARK
            //    IF RA > RAL THEN RA = RAL
            //        Q = 1D0/(1D0-RA)
            //    PRINT RA
            ra = q1 / q2;
            ral = 1d - (.1d / mark);

            if (ra > ral)
            {
                ra = ral;
            }
            q = 1d / (1d - ra);
            System.out.println(ra);

            //    1080 IF ISA = 0 THEN OPEN "O",#9, "NEWGUESS.DB"
            //    FOR I=1 TO NTEAM
            //    Q3 = Q
            //    IF ABS(XZ(I,0)) <= ABS(XZ(I,1)) THEN GOTO 1090
            //    Q4 = XZ(I,0)/(XZ(I,0)-XZ(I,1))
            //    IF Q4 > Q3 THEN GOTO 1090
            //    IF Q4 < 1D0 THEN Q4 = 1D0
            //    Q3 = Q4

            //    1090 R = LOG(XZ(I,2))+XZ(I,1)*Q3
            //    IF ISA = 0 THEN PRINT#9,R/FAC+XZM
            //XZ(I,0) = EXP(R)
            //    NEXT I
            for (int i = 0; i < numTeams; i++)
            {
                q3 = q;
                if (Math.abs(xz[i][0]) > Math.abs(xz[i][1]))
                {
                    q4 = xz[i][0] / (xz[i][0] - xz[i][1]);
                    if (q4 <= q3)
                    {
                        if (q4 < 1d)
                        {
                            q4 = 1d;
                        }
                        q3 = q4;
                    }
                }
                r = Math.log(xz[i][2]) + xz[i][1] * q3;
                if (!isa)
                {
                    double out = r / FAC + xzm;
                    System.out.println("ISA: " + out);
                }
                xz[i][0] = Math.exp(r);
            } // for: i

            //    IF ISA > 0 THEN GOTO 1099
            //    CLOSE #9
            //    PRINT "#9 CLOSED"
            //        1099 NEXT II
        } // for: ii

        if (setNn1ToZero)
        {
            nn1 = 0;
        }

        //        1100 II = NIT
        //    1110 PRINT#8,USING " ####";II;
        //    1111 PRINT#8, " ITERATIONS.  CRITERION UNMET FOR";
        //    1112 PRINT#8,USING " ###";MARK;
        //    1113 PRINT#8, " TEAMS."
        //        1115 CLOSE #8
        System.out.println(numberIterations + " ITERATIONS.  CRITERION UNMET FOR " + mark + " TEAMS.");

        //        1210 REM GET LOGIT
        //    OPEN "O",#9, "NEWGUESS.DB"
        //        1290 FOR I=1 TO NTEAM
        //    1320 PRINT#9,USING " +###.#################";LOG(XZ(I,NN1))/FAC+XZM
        //    1330 NEXT I
        //    1340 CLOSE #9
        //        2040 END

        for (int i = 0; i < numTeams; i++)
        {
            Team team = teams.get(i);
            double logit = Math.log(xz[i][nn1]) / FAC + xzm;
            team.setLogit(logit);
        }
    }
}