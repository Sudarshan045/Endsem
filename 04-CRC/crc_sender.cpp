#include <iostream>
#include <vector>
using namespace std;

int main()
{

    int m, bit;
    cout << "Enter message size : ";
    cin >> m;
    cout << "Enter message bits : " << endl;
    vector<int> msg;
    for (int i = 0; i < m; i++)
    {
        cin >> bit;
        msg.push_back(bit);
    }
    vector<int> sender = msg;
    int gen;
    cout << "Enter generator size : ";
    cin >> gen;

    vector<int> generator;
    cout << "Enter generator bits : " << endl;

    for (int i = 0; i < gen; i++)
    {
        cin >> bit;
        generator.push_back(bit);

        if (i == 0)
        {
            continue;
        }
        msg.push_back(0);
    }
    cout << "Dividend : ";
    for (int i = 0; i < msg.size(); i++)
    {
        cout << msg[i];
    }
    cout << "\nDivisor : ";
    for (int i = 0; i < gen; i++)
    {
        cout << generator[i];
    }

    for(int i =0;i<m;i++){
        if(msg[i]==1){
            for(int j =0;j<gen;j++){
                msg[i+j]^=generator[j];
            }
        }
    }

    for(int i =m;i<m+gen-1;i++){
        sender.push_back(msg[i]);
    }
    cout<<"\nSending msg : ";
    for(int i=0;i<sender.size();i++){
        cout<<sender[i];
    }

    return 0;
}

// Dividend : 1101010110000
// Divisor : 10011
// Sending msg : 1101010110101